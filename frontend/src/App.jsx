import { useEffect, useMemo, useRef, useState } from 'react';

const pretty = (value) => {
  if (typeof value === 'string') return value;
  return JSON.stringify(value, null, 2);
};

function Section({ title, subtitle, children }) {
  return (
    <section className="panel">
      <h2>{title}</h2>
      <p>{subtitle}</p>
      {children}
    </section>
  );
}

function App() {
  const [activePage, setActivePage] = useState('employee');
  const [baseUrl, setBaseUrl] = useState('http://localhost:8080');
  const [authToken, setAuthToken] = useState(() => localStorage.getItem('appraisal_jwt') || '');
  const [logs, setLogs] = useState([]);
  const [visibleCycles, setVisibleCycles] = useState([]);
  const [cycleAlerts, setCycleAlerts] = useState([]);
  const knownCycleIdsRef = useRef(new Set());

  const [managerId, setManagerId] = useState('1');
  const [employeeId, setEmployeeId] = useState('1');
  const [cycleId, setCycleId] = useState('1');
  const [goalId, setGoalId] = useState('1');
  const [evaluationId, setEvaluationId] = useState('1');
  const [appraisalId, setAppraisalId] = useState('1');

  const [login, setLogin] = useState({ email: 'hr@example.com', password: 'hr123' });
  const [hrAssign, setHrAssign] = useState({
    name: 'Manager One',
    email: 'manager1@example.com',
    password: 'manager123',
    role: 'MANAGER',
    permissions: 'TEAM_READ,APPRAISAL_REVIEW',
    department: 'Engineering',
    designation: 'Software Engineer',
    managerId: '1'
  });

  const [cycle, setCycle] = useState({
    name: 'FY 2026',
    startDate: '2026-01-01',
    endDate: '2026-12-31',
    status: 'ACTIVE'
  });

  const [goal, setGoal] = useState({
    title: 'Improve code quality',
    description: 'Reduce bugs by 30%',
    targetDate: '2026-09-30',
    managerRemarks: 'Track monthly',
    employeeRemarks: 'Will deliver',
    status: 'IN_PROGRESS',
    progress: 10
  });

  const [evaluation, setEvaluation] = useState({
    achievements: 'Delivered 3 major features',
    improvements: 'Need better estimation',
    organizationWork: 'Mentored interns',
    skills: 'Java, Spring Boot, SQL'
  });
  const [appraisalDraft, setAppraisalDraft] = useState({
    selfReview: 'Completed quarterly goals and improved delivery quality.'
  });

  const quickGuide = useMemo(
    () => [
      '1) Setup/HR page: login and create Manager + Employee + Cycle',
      '2) Employee page: create appraisal',
      '3) Manager page: view employee appraisal and review'
    ],
    []
  );

  const pushLog = (entry) => setLogs((prev) => [entry, ...prev].slice(0, 20));

  const addCycleAlert = (message) =>
    setCycleAlerts((prev) => [{ id: `${Date.now()}-${Math.random()}`, message }, ...prev].slice(0, 10));

  const updateAuthToken = (token) => {
    if (!token) {
      localStorage.removeItem('appraisal_jwt');
      setAuthToken('');
      return;
    }
    localStorage.setItem('appraisal_jwt', token);
    setAuthToken(token);
  };

  const refreshCycles = async ({ notifyOnNew = false } = {}) => {
    try {
      const res = await fetch(`${baseUrl}/cycles`, {
        headers: authToken ? { Authorization: `Bearer ${authToken}` } : undefined
      });
      if (!res.ok) return;

      const data = await res.json();
      if (!Array.isArray(data)) return;

      const sorted = [...data].sort((a, b) => (Number(b?.id) || 0) - (Number(a?.id) || 0));
      setVisibleCycles(sorted);

      if (sorted.length > 0) {
        const latestCycleId = String(sorted[0].id);
        const cycleExists = sorted.some((item) => String(item.id) === String(cycleId));
        if (!cycleExists) setCycleId(latestCycleId);
      }

      const knownIds = knownCycleIdsRef.current;
      const incomingIds = new Set(sorted.map((item) => item?.id).filter((id) => id != null));

      if (knownIds.size > 0 && notifyOnNew) {
        sorted
          .filter((item) => item?.id != null && !knownIds.has(item.id))
          .forEach((newCycle) => {
            addCycleAlert(`New cycle available: ${newCycle.name || 'Unnamed'} (${newCycle.status || 'UNKNOWN'})`);
          });
      }

      knownCycleIdsRef.current = incomingIds;
    } catch {
      // Ignore background poll errors to keep UI responsive.
    }
  };

  const apiCall = async ({ method, path, body, tag }) => {
    const url = `${baseUrl}${path}`;
    try {
      const headers = { 'Content-Type': 'application/json' };
      if (authToken) headers.Authorization = `Bearer ${authToken}`;

      const res = await fetch(url, {
        method,
        headers,
        body: body ? JSON.stringify(body) : undefined
      });

      const raw = await res.text();
      let data = raw;
      try {
        data = raw ? JSON.parse(raw) : '';
      } catch {
        data = raw;
      }

      pushLog({
        time: new Date().toLocaleTimeString(),
        tag,
        request: { method, url, body },
        response: { status: res.status, ok: res.ok, data }
      });

      if (data && typeof data === 'object') {
        if (tag.includes('Assign User') && data.role === 'MANAGER' && data.id) setManagerId(String(data.id));
        if (tag.includes('Assign User') && data.role === 'EMPLOYEE' && data.id) setEmployeeId(String(data.id));
      }

      if (tag === 'Create Cycle' && res.ok) {
        const cycleName = body?.name || 'Unnamed';
        addCycleAlert(`HR/Admin created cycle: ${cycleName}. Employee and Manager can now see it.`);
        refreshCycles({ notifyOnNew: false });
      }

      return { response: { status: res.status, ok: res.ok }, data };
    } catch (error) {
      pushLog({
        time: new Date().toLocaleTimeString(),
        tag,
        request: { method, url, body },
        response: { status: 'NETWORK_ERROR', ok: false, data: String(error) }
      });
      return { response: { status: 'NETWORK_ERROR', ok: false }, data: String(error) };
    }
  };

  const handleLogin = async ({ path, tag }) => {
    const result = await apiCall({ method: 'POST', path, body: login, tag });
    const token = result?.data?.token;
    if (result?.response?.ok && token) {
      updateAuthToken(token);
    }
  };

  const parsePermissions = (value) =>
    value
      .split(',')
      .map((v) => v.trim())
      .filter(Boolean);

  const resolveManagerIdByName = async (name) => {
    const trimmed = (name || '').trim().toLowerCase();
    if (!trimmed) return null;

    try {
      const res = await fetch(`${baseUrl}/manager`, {
        headers: authToken ? { Authorization: `Bearer ${authToken}` } : undefined
      });
      const managers = await res.json();
      if (!Array.isArray(managers)) return null;

      const found = managers.find((manager) => (manager?.name || '').trim().toLowerCase() === trimmed);
      return found?.id || null;
    } catch {
      return null;
    }
  };

  useEffect(() => {
    refreshCycles({ notifyOnNew: false });
  }, [baseUrl, authToken]);

  useEffect(() => {
    if (activePage !== 'employee' && activePage !== 'manager') return;

    refreshCycles({ notifyOnNew: true });
    const timer = setInterval(() => refreshCycles({ notifyOnNew: true }), 10000);
    return () => clearInterval(timer);
  }, [activePage, baseUrl, cycleId, authToken]);

  return (
    <div className={`app-shell page-${activePage}`}>
      <header className="hero">
        <div>
          <h1>Appraisal System</h1>
          <p>Separate views for Setup, Employee, and Manager</p>
        </div>
        <div className="base-url">
          <label htmlFor="baseUrl">Base URL</label>
          <input
            id="baseUrl"
            value={baseUrl}
            onChange={(e) => setBaseUrl(e.target.value)}
            placeholder="http://localhost:8080"
          />
          <small>JWT: {authToken ? 'Stored (Bearer token attached to API calls)' : 'Not logged in'}</small>
        </div>
      </header>

      <nav className="tabs panel">
        <button className={activePage === 'setup' ? 'active' : ''} onClick={() => setActivePage('setup')}>
          Setup / HR
        </button>
        <button className={activePage === 'employee' ? 'active' : ''} onClick={() => setActivePage('employee')}>
          Employee Page
        </button>
        <button className={activePage === 'manager' ? 'active' : ''} onClick={() => setActivePage('manager')}>
          Manager Page
        </button>
      </nav>

      <div className="guide panel">
        <h2>Execution Order</h2>
        <ul>
          {quickGuide.map((item) => (
            <li key={item}>{item}</li>
          ))}
        </ul>
      </div>

      <div className="id-strip panel">
        <h2>Working IDs</h2>
        <div className="grid-6">
          <label>
            Manager ID
            <input value={managerId} onChange={(e) => setManagerId(e.target.value)} />
          </label>
          <label>
            Employee ID
            <input value={employeeId} onChange={(e) => setEmployeeId(e.target.value)} />
          </label>
          <label>
            Cycle ID
            <input value={cycleId} onChange={(e) => setCycleId(e.target.value)} />
          </label>
          <label>
            Goal ID
            <input value={goalId} onChange={(e) => setGoalId(e.target.value)} />
          </label>
          <label>
            Evaluation ID
            <input value={evaluationId} onChange={(e) => setEvaluationId(e.target.value)} />
          </label>
          <label>
            Appraisal ID
            <input value={appraisalId} onChange={(e) => setAppraisalId(e.target.value)} />
          </label>
        </div>
      </div>

      {activePage === 'setup' && (
        <main className="layout setup-layout">
          <Section title="Auth Login" subtitle="Test login for seeded user or any created user">
            <div className="grid-2">
              <label>
                Email
                <input value={login.email} onChange={(e) => setLogin((s) => ({ ...s, email: e.target.value }))} />
              </label>
              <label>
                Password
                <input
                  type="password"
                  value={login.password}
                  onChange={(e) => setLogin((s) => ({ ...s, password: e.target.value }))}
                />
              </label>
            </div>
            <div className="button-row">
              <button onClick={() => handleLogin({ path: '/auth/login', tag: 'Auth Login' })}>
                POST /auth/login
              </button>
              <button
                className="ghost"
                onClick={() => handleLogin({ path: '/api/auth/login', tag: 'API Auth Login' })}
              >
                POST /api/auth/login
              </button>
              <button className="ghost" onClick={() => updateAuthToken('')}>
                Clear JWT
              </button>
            </div>
          </Section>

          <Section title="HR User Assignment" subtitle="Create manager/employee and auto-fill IDs from response">
            <div className="grid-3">
              <label>
                Name
                <input value={hrAssign.name} onChange={(e) => setHrAssign((s) => ({ ...s, name: e.target.value }))} />
              </label>
              <label>
                Email
                <input value={hrAssign.email} onChange={(e) => setHrAssign((s) => ({ ...s, email: e.target.value }))} />
              </label>
              <label>
                Password
                <input
                  type="password"
                  value={hrAssign.password}
                  onChange={(e) => setHrAssign((s) => ({ ...s, password: e.target.value }))}
                />
              </label>
              <label>
                Role
                <select value={hrAssign.role} onChange={(e) => setHrAssign((s) => ({ ...s, role: e.target.value }))}>
                  <option value="MANAGER">MANAGER</option>
                  <option value="EMPLOYEE">EMPLOYEE</option>
                  <option value="HR">HR</option>
                </select>
              </label>
              <label>
                Permissions
                <input
                  value={hrAssign.permissions}
                  onChange={(e) => setHrAssign((s) => ({ ...s, permissions: e.target.value }))}
                />
              </label>
              <label>
                Manager ID
                <input
                  value={hrAssign.managerId}
                  onChange={(e) => setHrAssign((s) => ({ ...s, managerId: e.target.value }))}
                />
              </label>
              <label>
                Department
                <input
                  value={hrAssign.department}
                  onChange={(e) => setHrAssign((s) => ({ ...s, department: e.target.value }))}
                />
              </label>
              <label>
                Designation
                <input
                  value={hrAssign.designation}
                  onChange={(e) => setHrAssign((s) => ({ ...s, designation: e.target.value }))}
                />
              </label>
            </div>
            <div className="button-row">
              <button
                onClick={() =>
                  apiCall({
                    method: 'POST',
                    path: '/hr/assign-user',
                    body: {
                      name: hrAssign.name,
                      email: hrAssign.email,
                      password: hrAssign.password,
                      role: hrAssign.role,
                      permissions: parsePermissions(hrAssign.permissions),
                      department: hrAssign.department,
                      designation: hrAssign.designation,
                      managerId: hrAssign.role === 'EMPLOYEE' ? Number(hrAssign.managerId) : null
                    },
                    tag: 'HR Assign User'
                  })
                }
              >
                POST /hr/assign-user
              </button>
              <button
                className="ghost"
                onClick={() =>
                  apiCall({
                    method: 'POST',
                    path: '/hr/bootstrap',
                    body: { name: hrAssign.name, email: hrAssign.email, password: hrAssign.password },
                    tag: 'HR Bootstrap'
                  })
                }
              >
                POST /hr/bootstrap
              </button>
            </div>
          </Section>


          <Section title="Appraisal Cycle" subtitle="Create and load cycle IDs">
            <div className="grid-2">
              <label>
                Name
                <input value={cycle.name} onChange={(e) => setCycle((s) => ({ ...s, name: e.target.value }))} />
              </label>
              <label>
                Status
                <input value={cycle.status} onChange={(e) => setCycle((s) => ({ ...s, status: e.target.value }))} />
              </label>
              <label>
                Start Date
                <input
                  type="date"
                  value={cycle.startDate}
                  onChange={(e) => setCycle((s) => ({ ...s, startDate: e.target.value }))}
                />
              </label>
              <label>
                End Date
                <input type="date" value={cycle.endDate} onChange={(e) => setCycle((s) => ({ ...s, endDate: e.target.value }))} />
              </label>
            </div>
            <div className="button-row">
              <button onClick={() => apiCall({ method: 'POST', path: '/cycles', body: cycle, tag: 'Create Cycle' })}>
                POST /cycles
              </button>
              <button className="ghost" onClick={() => apiCall({ method: 'GET', path: '/cycles', tag: 'Get Cycles' })}>
                GET /cycles
              </button>
            </div>
          </Section>
        </main>
      )}

      {activePage === 'employee' && (
        <main className="layout employee-layout">
          <Section title="Cycle Notifications" subtitle="New cycles created by HR/Admin appear here automatically">
            {cycleAlerts.length === 0 && <div className="empty">No cycle notifications yet.</div>}
            {cycleAlerts.length > 0 && (
              <div className="notice-list">
                {cycleAlerts.map((notice) => (
                  <article key={notice.id} className="notice-item">
                    <p>{notice.message}</p>
                  </article>
                ))}
              </div>
            )}
            <div className="button-row">
              <button className="ghost" onClick={() => refreshCycles({ notifyOnNew: true })}>
                Refresh Cycles
              </button>
            </div>
          </Section>

          <Section title="Available Cycles" subtitle="Employee view of cycles published by HR/Admin">
            {visibleCycles.length === 0 && <div className="empty">No cycles available.</div>}
            {visibleCycles.length > 0 && (
              <div className="cycle-list">
                {visibleCycles.map((item) => (
                  <article key={item.id} className="cycle-item">
                    <strong>{item.name || 'Unnamed Cycle'}</strong>
                    <p>
                      ID: {item.id} | Status: {item.status || 'UNKNOWN'}
                    </p>
                    <p>
                      {item.startDate || '-'} to {item.endDate || '-'}
                    </p>
                  </article>
                ))}
              </div>
            )}
          </Section>

          <Section title="Employee Appraisal" subtitle="Create and fetch employee appraisal">
            <div className="grid-2">
              <label>
                Self Review
                <textarea
                  rows="4"
                  value={appraisalDraft.selfReview}
                  onChange={(e) => setAppraisalDraft({ selfReview: e.target.value })}
                />
              </label>
            </div>
            <div className="button-row">
              <button
                onClick={() =>
                  apiCall({
                    method: 'POST',
                    path: `/appraisals/employee/${employeeId}`,
                    body: appraisalDraft,
                    tag: 'Create Appraisal'
                  })
                }
              >
                Create Appraisal
              </button>
              <button
                className="ghost"
                onClick={() =>
                  apiCall({ method: 'GET', path: `/appraisals/employee/${employeeId}`, tag: 'Get Appraisals By Employee' })
                }
              >
                Get Employee Appraisals
              </button>
            </div>
          </Section>

          <Section title="Employee Goals" subtitle="Create, fetch, and update goals for employee/cycle">
            <div className="grid-2">
              <label>
                Title
                <input value={goal.title} onChange={(e) => setGoal((s) => ({ ...s, title: e.target.value }))} />
              </label>
              <label>
                Status
                <input value={goal.status} onChange={(e) => setGoal((s) => ({ ...s, status: e.target.value }))} />
              </label>
              <label>
                Description
                <input value={goal.description} onChange={(e) => setGoal((s) => ({ ...s, description: e.target.value }))} />
              </label>
              <label>
                Target Date
                <input type="date" value={goal.targetDate} onChange={(e) => setGoal((s) => ({ ...s, targetDate: e.target.value }))} />
              </label>
              <label>
                Progress
                <input
                  type="number"
                  min="0"
                  max="100"
                  value={goal.progress}
                  onChange={(e) => setGoal((s) => ({ ...s, progress: Number(e.target.value) }))}
                />
              </label>
              <label>
                Manager Remarks
                <input
                  value={goal.managerRemarks}
                  onChange={(e) => setGoal((s) => ({ ...s, managerRemarks: e.target.value }))}
                />
              </label>
              <label>
                Employee Remarks
                <input
                  value={goal.employeeRemarks}
                  onChange={(e) => setGoal((s) => ({ ...s, employeeRemarks: e.target.value }))}
                />
              </label>
            </div>
            <div className="button-row">
              <button
                onClick={() =>
                  apiCall({
                    method: 'POST',
                    path: `/goals/employee/${employeeId}/cycle/${cycleId}`,
                    body: goal,
                    tag: 'Create Goal'
                  })
                }
              >
                Create Goal
              </button>
              <button
                className="ghost"
                onClick={() => apiCall({ method: 'GET', path: `/goals/employee/${employeeId}`, tag: 'Get Goals By Employee' })}
              >
                Get Goals
              </button>
              <button
                className="ghost"
                onClick={() => apiCall({ method: 'PUT', path: `/goals/${goalId}`, body: goal, tag: 'Update Goal' })}
              >
                Update Goal
              </button>
            </div>
          </Section>

          <Section title="Self Evaluation" subtitle="Save draft, submit, and view evaluations">
            <div className="grid-2">
              <label>
                Achievements
                <textarea
                  rows="3"
                  value={evaluation.achievements}
                  onChange={(e) => setEvaluation((s) => ({ ...s, achievements: e.target.value }))}
                />
              </label>
              <label>
                Improvements
                <textarea
                  rows="3"
                  value={evaluation.improvements}
                  onChange={(e) => setEvaluation((s) => ({ ...s, improvements: e.target.value }))}
                />
              </label>
              <label>
                Organization Work
                <textarea
                  rows="3"
                  value={evaluation.organizationWork}
                  onChange={(e) => setEvaluation((s) => ({ ...s, organizationWork: e.target.value }))}
                />
              </label>
              <label>
                Skills
                <textarea rows="3" value={evaluation.skills} onChange={(e) => setEvaluation((s) => ({ ...s, skills: e.target.value }))} />
              </label>
            </div>
            <div className="button-row">
              <button
                onClick={() =>
                  apiCall({
                    method: 'POST',
                    path: `/evaluations/employee/${employeeId}/cycle/${cycleId}`,
                    body: evaluation,
                    tag: 'Save Evaluation Draft'
                  })
                }
              >
                Save Draft
              </button>
              <button
                className="ghost"
                onClick={() => apiCall({ method: 'PUT', path: `/evaluations/submit/${evaluationId}`, tag: 'Submit Evaluation' })}
              >
                Submit
              </button>
              <button
                className="ghost"
                onClick={() => apiCall({ method: 'GET', path: `/evaluations/employee/${employeeId}`, tag: 'Get Evaluations' })}
              >
                Get Evaluations
              </button>
            </div>
          </Section>
        </main>
      )}

      {activePage === 'manager' && (
        <main className="layout manager-layout">
          <Section title="Cycle Notifications" subtitle="New cycles created by HR/Admin appear here automatically">
            {cycleAlerts.length === 0 && <div className="empty">No cycle notifications yet.</div>}
            {cycleAlerts.length > 0 && (
              <div className="notice-list">
                {cycleAlerts.map((notice) => (
                  <article key={notice.id} className="notice-item">
                    <p>{notice.message}</p>
                  </article>
                ))}
              </div>
            )}
            <div className="button-row">
              <button className="ghost" onClick={() => refreshCycles({ notifyOnNew: true })}>
                Refresh Cycles
              </button>
            </div>
          </Section>

          <Section title="Available Cycles" subtitle="Manager view of cycles published by HR/Admin">
            {visibleCycles.length === 0 && <div className="empty">No cycles available.</div>}
            {visibleCycles.length > 0 && (
              <div className="cycle-list">
                {visibleCycles.map((item) => (
                  <article key={item.id} className="cycle-item">
                    <strong>{item.name || 'Unnamed Cycle'}</strong>
                    <p>
                      ID: {item.id} | Status: {item.status || 'UNKNOWN'}
                    </p>
                    <p>
                      {item.startDate || '-'} to {item.endDate || '-'}
                    </p>
                  </article>
                ))}
              </div>
            )}
          </Section>

          <Section title="Manager Login" subtitle="Login with manager email/password">
            <div className="grid-2">
              <label>
                Manager Email
                <input value={login.email} onChange={(e) => setLogin((s) => ({ ...s, email: e.target.value }))} />
              </label>
              <label>
                Password
                <input
                  type="password"
                  value={login.password}
                  onChange={(e) => setLogin((s) => ({ ...s, password: e.target.value }))}
                />
              </label>
            </div>
            <div className="button-row">
              <button onClick={() => handleLogin({ path: '/auth/login', tag: 'Manager Login' })}>
                Manager Login
              </button>
              <button className="ghost" onClick={() => updateAuthToken('')}>
                Clear JWT
              </button>
            </div>
          </Section>

          <Section title="Team & Review" subtitle="Manager APIs">
            <div className="button-row">
              <button className="ghost" onClick={() => apiCall({ method: 'GET', path: '/manager', tag: 'Get Managers' })}>
                Get Managers
              </button>
              <button
                className="ghost"
                onClick={() => apiCall({ method: 'GET', path: `/manager/team/${managerId}`, tag: 'Get Team' })}
              >
                Get Team
              </button>
              <button
                className="ghost"
                onClick={() => apiCall({ method: 'GET', path: `/appraisals/employee/${employeeId}`, tag: 'Get Employee Appraisals' })}
              >
                Get Employee Appraisals
              </button>
              <button
                onClick={() =>
                  apiCall({
                    method: 'PUT',
                    path: `/manager/review/${appraisalId}?feedback=Good%20work&rating=4`,
                    tag: 'Review Appraisal'
                  })
                }
              >
                Review Appraisal
              </button>
            </div>
            <small>Review requires an existing appraisal row in SUBMITTED status.</small>
          </Section>
        </main>
      )}

      <section className="panel response-panel">
        <h2>API Response Console</h2>
        <p>Latest API calls appear first.</p>
        <div className="log-list">
          {logs.length === 0 && <div className="empty">No API calls yet.</div>}
          {logs.map((entry, index) => (
            <article key={`${entry.time}-${index}`} className="log-item">
              <div className="log-head">
                <strong>{entry.tag}</strong>
                <span>{entry.time}</span>
              </div>
              <pre>{pretty(entry.request)}</pre>
              <pre className={entry.response.ok ? 'ok' : 'err'}>{pretty(entry.response)}</pre>
            </article>
          ))}
        </div>
      </section>
    </div>
  );
}

export default App;
