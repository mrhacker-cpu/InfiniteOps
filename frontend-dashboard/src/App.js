import React, { useState, useEffect, useRef } from 'react';
import { 
  Shield, Play, CheckCircle, AlertTriangle, RefreshCw, 
  Bell, Database, Terminal, Server, LogOut, Plus, 
  Check, Info, Activity, Layers, User, Settings,
  Sun, Moon, Lock
} from 'lucide-react';
import './styles/App.css';

// Standard fallback configurations and mock data
const EUREKA_MOCK_SERVICES = [
  { name: 'discovery-server', port: 8761, status: 'ONLINE', role: 'Netflix Eureka Registry & discovery service mesh mapping', heap: '112MB / 512MB', db: 'N/A (In-memory metadata registry)', schema: 'N/A', trace: '99.8% capture rate', threads: '14/50 active' },
  { name: 'config-server', port: 8888, status: 'ONLINE', role: 'Centralized Native filesystem configurations system properties loader', heap: '98MB / 512MB', db: 'N/A (Configuration file server)', schema: 'N/A', trace: '98.5% capture rate', threads: '8/50 active' },
  { name: 'api-gateway', port: 8080, status: 'ONLINE', role: 'Spring Cloud Gateway edge router & jwt validity filters validator proxy', heap: '142MB / 1024MB', db: 'N/A (Stateless network router)', schema: 'N/A', trace: '100% capture rate', threads: '32/200 active' },
  { name: 'auth-service', port: 8081, status: 'ONLINE', role: 'BCrypt security credentials manager & JWT validation keys issuer', heap: '124MB / 1024MB', db: 'postgres_auth (4.2MB / 100MB)', schema: 'V2__seed_roles_and_admin.sql', trace: '99.2% capture rate', threads: '18/100 active' },
  { name: 'release-service', port: 8082, status: 'ONLINE', role: 'Releases promotion workflow supervisor & Kafka approved events publisher', heap: '118MB / 1024MB', db: 'postgres_releases (1.8MB / 100MB)', schema: 'V1__init_releases.sql', trace: '99.4% capture rate', threads: '12/100 active' },
  { name: 'deployment-service', port: 8083, status: 'ONLINE', role: 'Smart Rollback recovery engine, feign triggers, & circuit breakers fallback', heap: '186MB / 1024MB', db: 'postgres_deployments (6.4MB / 100MB)', schema: 'V1__init_deployments.sql', trace: '99.6% capture rate', threads: '45/150 active' },
  { name: 'notification-service', port: 8084, status: 'ONLINE', role: 'Asynchronous Kafka brokers consumer & client event drawer broadcaster', heap: '96MB / 512MB', db: 'postgres_notifications (3.2MB / 100MB)', schema: 'V1__init_notifications.sql', trace: '97.8% capture rate', threads: '10/50 active' },
  { name: 'audit-service', port: 8085, status: 'ONLINE', role: 'Compliance governance activity audit logging consumer & telemetries ledger', heap: '104MB / 512MB', db: 'postgres_audits (8.5MB / 100MB)', schema: 'V1__init_audits.sql', trace: '99.1% capture rate', threads: '15/50 active' }
];

const INITIAL_RELEASES = [
  { id: '1', version: 'v1.2.0', description: 'Enterprise core database integration migrations', targetEnvironment: 'PROD', status: 'DEPLOYED', createdBy: 'developer', approvedBy: 'admin', createdAt: '2026-05-20T10:00:00Z', approvedAt: '2026-05-20T11:30:00Z' },
  { id: '2', version: 'v1.3.0', description: 'Kafka asynchronous orchestration pipelines', targetEnvironment: 'PROD', status: 'DEPLOYED', createdBy: 'devops', approvedBy: 'admin', createdAt: '2026-05-22T09:00:00Z', approvedAt: '2026-05-22T10:15:00Z' },
  { id: '3', version: 'v1.4.0', description: 'Flyway database schema and MapStruct conversions', targetEnvironment: 'STAGING', status: 'APPROVED', createdBy: 'developer', approvedBy: 'admin', createdAt: '2026-05-24T14:00:00Z', approvedAt: '2026-05-24T15:00:00Z' },
  { id: '4', version: 'v1.5.0-rc1', description: 'Smart Rollback incident reporting engine patch', targetEnvironment: 'QA', status: 'READY', createdBy: 'developer', approvedBy: null, createdAt: '2026-05-25T11:00:00Z', approvedAt: null },
  { id: '5', version: 'v1.5.0', description: 'Resilience4j retry circuit breakers config parameters', targetEnvironment: 'DEV', status: 'DRAFT', createdBy: 'developer', approvedBy: null, createdAt: '2026-05-26T08:00:00Z', approvedAt: null }
];

const INITIAL_ALERTS = [
  { id: 'a1', type: 'RELEASE_APPROVED', title: 'Release Approved: v1.3.0', message: 'The software release version v1.3.0 has been approved by admin and is now ready for deployment.', read: true, timestamp: '2026-05-22T10:15:00Z' },
  { id: 'a2', type: 'DEPLOYMENT_SUCCESS', title: 'Deployment Successful: v1.3.0', message: 'Hooray! Version v1.3.0 has been successfully deployed and verified in environment PROD.', read: false, timestamp: '2026-05-22T10:45:00Z' }
];

function App() {
  const [theme, setTheme] = useState(() => {
    try {
      return localStorage.getItem('theme') || 'light';
    } catch (e) {
      return 'light';
    }
  });

  useEffect(() => {
    document.documentElement.setAttribute('data-theme', theme);
    try {
      localStorage.setItem('theme', theme);
    } catch (e) {}
  }, [theme]);

  // Navigation & Authentication
  const [selectedNode, setSelectedNode] = useState(EUREKA_MOCK_SERVICES[2]); // Default to api-gateway
  const [expandedAlertId, setExpandedAlertId] = useState(null);
  const [activeStage, setActiveStage] = useState(-1);
  const [pipelineState, setPipelineState] = useState('IDLE'); // IDLE, RUNNING, SUCCESS, FAILED, ROLLING_BACK, ROLLED_BACK
  const [token, setToken] = useState(() => {
    try {
      return localStorage.getItem('token') || null;
    } catch (e) {
      return null;
    }
  });

  const [user, setUser] = useState(() => {
    try {
      const storedUser = localStorage.getItem('user');
      if (storedUser === 'undefined' || storedUser === 'null') {
        localStorage.removeItem('user');
        localStorage.removeItem('token');
        return null;
      }
      if (storedUser) {
        const parsed = JSON.parse(storedUser);
        if (!parsed || !parsed.roles || !Array.isArray(parsed.roles)) {
          localStorage.removeItem('user');
          localStorage.removeItem('token');
          return null;
        }
        return parsed;
      }
      return null;
    } catch (e) {
      try {
        localStorage.removeItem('user');
        localStorage.removeItem('token');
      } catch (err) {}
      return null;
    }
  });
  const [usernameInput, setUsernameInput] = useState('admin');
  const [passwordInput, setPasswordInput] = useState('password');
  const [activeTab, setActiveTab] = useState('dashboard');

  // Business States
  const [releases, setReleases] = useState(INITIAL_RELEASES);
  const [deployments, setDeployments] = useState([
    { id: 'd1', releaseId: '1', version: 'v1.2.0', environment: 'PROD', status: 'SUCCESS', triggeredBy: 'admin', triggeredAt: '2026-05-20T11:45:00Z', completedAt: '2026-05-20T11:48:00Z' },
    { id: 'd2', releaseId: '2', version: 'v1.3.0', environment: 'PROD', status: 'SUCCESS', triggeredBy: 'devops', triggeredAt: '2026-05-22T10:30:00Z', completedAt: '2026-05-22T10:33:00Z' }
  ]);
  const [rollbacks, setRollbacks] = useState([]);
  const [alerts, setAlerts] = useState(INITIAL_ALERTS);

  // Simulation Controls in Dashboard Cockpit
  const [simulateFailure, setSimulateFailure] = useState(false);
  const [activeDeployment, setActiveDeployment] = useState(null);
  const [consoleLogs, setConsoleLogs] = useState([]);
  const consoleBottomRef = useRef(null);

  // Forms / Modals
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [newVersion, setNewVersion] = useState('');
  const [newDescription, setNewDescription] = useState('');
  const [newEnv, setNewEnv] = useState('DEV');

  // UI Toast Alert
  const [toast, setToast] = useState(null);
  const isDevOpsOrAdmin = user && user.roles && (user.roles.includes('DEVOPS_ENGINEER') || user.roles.includes('ADMIN'));

  // Auto-scroll console
  useEffect(() => {
    if (consoleBottomRef.current) {
      consoleBottomRef.current.scrollIntoView({ behavior: 'smooth' });
    }
  }, [consoleLogs]);

  const showToast = (message, type = 'info') => {
    setToast({ message, type });
    setTimeout(() => setToast(null), 4000);
  };

  const handleLogin = (e) => {
    e.preventDefault();
    if (passwordInput !== 'password') {
      showToast('Invalid credentials (demo password is "password")', 'error');
      return;
    }
    
    // Resolve roles based on username selection
    let roles = ['VIEWER'];
    if (usernameInput === 'admin') roles = ['ADMIN', 'DEVOPS_ENGINEER'];
    else if (usernameInput === 'devops') roles = ['DEVOPS_ENGINEER'];
    else if (usernameInput === 'developer') roles = ['DEVELOPER'];

    const loggedInUser = {
      username: usernameInput,
      email: `${usernameInput}@infiniteops.com`,
      roles: roles
    };

    const mockToken = 'mock-jwt-token-' + Math.random().toString(36).substr(2);
    localStorage.setItem('token', mockToken);
    localStorage.setItem('user', JSON.stringify(loggedInUser));

    setToken(mockToken);
    setUser(loggedInUser);
    showToast(`Successfully authenticated as ${usernameInput.toUpperCase()}`, 'success');
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setToken(null);
    setUser(null);
    showToast('Successfully logged out');
  };

  // ----------------------------------------------------
  // Release Handlers
  // ----------------------------------------------------
  const handleCreateRelease = (e) => {
    e.preventDefault();
    if (!/^v\d+\.\d+\.\d+$/.test(newVersion)) {
      showToast('Version must follow semantic layout, e.g. v1.5.0', 'error');
      return;
    }

    const created = {
      id: Math.random().toString(36).substr(2, 9),
      version: newVersion,
      description: newDescription,
      targetEnvironment: newEnv,
      status: 'DRAFT',
      createdBy: user.username,
      approvedBy: null,
      createdAt: new Date().toISOString(),
      approvedAt: null
    };

    setReleases([created, ...releases]);
    setShowCreateModal(false);
    setNewVersion('');
    setNewDescription('');
    showToast(`Release version ${newVersion} created successfully in DRAFT`, 'success');
  };

  const handleSubmitRelease = (id) => {
    setReleases(releases.map(r => r.id === id ? { ...r, status: 'READY' } : r));
    showToast('Release submitted for approval');
  };

  const handleApproveRelease = (id) => {
    const updatedReleases = releases.map(r => {
      if (r.id === id) {
        const approved = {
          ...r,
          status: 'APPROVED',
          approvedBy: user.username,
          approvedAt: new Date().toISOString()
        };
        // Fire simulated Kafka event
        triggerKafkaAlert('RELEASE_APPROVED', `Release Approved: ${approved.version}`, 
          `The software release version ${approved.version} has been approved by ${user.username} and is now ready for deployment in ${approved.targetEnvironment}.`);
        return approved;
      }
      return r;
    });

    setReleases(updatedReleases);
    showToast('Release approved successfully! Kafka event release-approved published.', 'success');
  };

  // ----------------------------------------------------
  // Kafka Simulator
  // ----------------------------------------------------
  const triggerKafkaAlert = (type, title, message) => {
    const newAlert = {
      id: 'alert-' + Math.random().toString(36).substr(2, 5),
      type,
      title,
      message,
      read: false,
      timestamp: new Date().toISOString()
    };
    setAlerts(prev => [newAlert, ...prev]);
  };

  // ----------------------------------------------------
  // Asynchronous Deployment Pipeline & Smart Rollback Engine Simulation
  // ----------------------------------------------------
  const startDeploymentPipeline = (release) => {
    if (activeDeployment) {
      showToast('Another deployment is currently running in the cockpit!', 'error');
      return;
    }

    const deployId = 'd-' + Math.random().toString(36).substr(2, 5);
    const environment = release.targetEnvironment;
    const version = release.version;

    const newDeploy = {
      id: deployId,
      releaseId: release.id,
      version: version,
      environment: environment,
      status: 'RUNNING',
      triggeredBy: user.username,
      triggeredAt: new Date().toISOString(),
      completedAt: null
    };

    setDeployments([newDeploy, ...deployments]);
    setActiveDeployment(newDeploy);
    setPipelineState('RUNNING');
    setActiveStage(0);
    setActiveTab('deployments'); // Switch to deploy console view

    // Initialize execution logs
    setConsoleLogs([
      { time: '0.00s', type: 'info', msg: `[INFO] Initializing deployment pipeline for Release ID: ${release.id}` },
      { time: '0.01s', type: 'info', msg: `[INFO] Requesting token validation downstream via API Gateway...` },
      { time: '0.50s', type: 'info', msg: `[INFO] Gateway verified identity headers: X-User-Id, X-User-Roles=DEVOPS_ENGINEER` },
      { time: '1.20s', type: 'info', msg: `[INFO] Kafka Event published: Topic 'deployment-started' -> DEPLOYMENT_STARTED payload emitted.` }
    ]);

    triggerKafkaAlert('DEPLOYMENT_STARTED', `Deployment Triggered: ${version}`, 
      `Deployment pipeline has successfully started for version ${version} in environment ${environment}. Triggered by: ${user.username}`);

    let stageIndex = 0;
    const stages = [
      { name: 'Environment Pre-check', run: 'Verifying environment targets, cluster availability...', done: 'Pre-check completed. Cluster nodes healthy.' },
      { name: 'Artifact Acquisition', run: 'Pulling build artifact from Nexus repository...', done: 'Artifact pulled. Size: 114MB. Checksum matches.' },
      { name: 'Configuration Mapping', run: 'Fetching shared configuration profiles dev/staging from config-server...', done: 'Configuration properties mapped successfully.' },
      { name: 'Service Provisioning', run: 'Deploying docker containers, binding service interfaces...', done: 'Service containers online. Port 8080 exposed.' },
      { name: 'Health Probe validation', run: 'Polling Spring Boot Actuator /actuator/health for readiness...', done: 'Readiness probe replied HTTP 200 OK.' }
    ];

    const runNextStage = () => {
      if (stageIndex >= stages.length) {
        // Success Path complete
        const completedTime = new Date().toISOString();
        setDeployments(prev => prev.map(d => d.id === deployId ? { ...d, status: 'SUCCESS', completedAt: completedTime } : d));
        setReleases(prev => prev.map(r => r.id === release.id ? { ...r, status: 'DEPLOYED' } : r));
        setPipelineState('SUCCESS');
        setActiveStage(5);
        
        setConsoleLogs(prev => [
          ...prev,
          { time: '10.00s', type: 'success', msg: `[SUCCESS] Stage 'Health Probe validation' responded HTTP 200 OK.` },
          { time: '10.50s', type: 'success', msg: `[SUCCESS] Deployment complete. Syncing release state to DEPLOYED via OpenFeign...` },
          { time: '11.00s', type: 'info', msg: `[INFO] Feign call success. Status set to DEPLOYED in release-service database.` },
          { time: '11.50s', type: 'success', msg: `[SUCCESS] Pipeline finalized! Kafka Event 'deployment-success' emitted.` }
        ]);

        triggerKafkaAlert('DEPLOYMENT_SUCCESS', `Deployment Successful: ${version}`, 
          `Hooray! Version ${version} has been successfully deployed and verified in environment ${environment}.`);

        showToast(`Deployment of version ${version} to ${environment} completed successfully!`, 'success');
        setActiveDeployment(null);
        return;
      }

      const currentStage = stages[stageIndex];
      setActiveStage(stageIndex);
      setConsoleLogs(prev => [
        ...prev,
        { time: `${(stageIndex * 2 + 2).toFixed(2)}s`, type: 'info', msg: `[RUNNING] Stage: '${currentStage.name}' - ${currentStage.run}` }
      ]);

      setTimeout(() => {
        // Evaluate simulated failure trigger
        if (simulateFailure && stageIndex === 3) {
          // Trigger failure on Service Provisioning
          setDeployments(prev => prev.map(d => d.id === deployId ? { ...d, status: 'FAILED', completedAt: new Date().toISOString() } : d));
          setPipelineState('FAILED');
          setActiveStage(3);
          setConsoleLogs(prev => [
            ...prev,
            { time: '7.80s', type: 'failed', msg: `[ERROR] Stage 'Service Provisioning' failed: Simulated container runtime engine panic!` },
            { time: '8.00s', type: 'failed', msg: `[CRITICAL] Deployment pipeline aborted. Status transitioned to FAILED.` },
            { time: '8.20s', type: 'info', msg: `[INFO] Kafka Event published: Topic 'deployment-failed' -> DEPLOYMENT_FAILED.` },
            { time: '9.00s', type: 'info', msg: `[WARN] SMART ROLLBACK ENGINE AUTO-TRIGGERED! Scanning history in env ${environment}...` }
          ]);

          triggerKafkaAlert('DEPLOYMENT_FAILED', `Deployment Failed: ${version}`, 
            `Alert! The deployment of version ${version} failed in environment ${environment}. Simulated failure active.`);

          // Sleep before rollback
          setTimeout(() => {
            triggerSmartRollbackEngine(deployId, version, environment, release.id);
          }, 2500);

          return;
        }

        setConsoleLogs(prev => [
          ...prev,
          { time: `${(stageIndex * 2 + 3.8).toFixed(2)}s`, type: 'success', msg: `[SUCCESS] Stage: '${currentStage.name}' - ${currentStage.done}` }
        ]);

        stageIndex++;
        setActiveStage(stageIndex);
        setTimeout(runNextStage, 1500);

      }, 1500);
    };

    setTimeout(runNextStage, 1500);
  };

  const triggerSmartRollbackEngine = (deployId, failedVersion, environment, releaseId) => {
    // Search for last stable successful deployment in this environment
    const stableHistory = deployments.filter(d => d.environment === environment && d.status === 'SUCCESS');
    
    if (stableHistory.length > 0) {
      const stableVersion = stableHistory[0].version;
      setPipelineState('ROLLING_BACK');
      
      setConsoleLogs(prev => [
        ...prev,
        { time: '11.00s', type: 'info', msg: `[INFO] Last stable successful deployment found: ${stableVersion}.` },
        { time: '11.50s', type: 'info', msg: `[INFO] Initiating automated rollback remediation...` },
        { time: '12.00s', type: 'info', msg: `[RUNNING] Restoring configurations for version ${stableVersion} into containers...` }
      ]);

      setTimeout(() => {
        const rollbackIncident = {
          id: 'rb-' + Math.random().toString(36).substr(2, 5),
          deploymentId: deployId,
          failedVersion: failedVersion,
          restoredVersion: stableVersion,
          triggerReason: 'Simulated container runtime engine panic!',
          triggeredAt: new Date().toISOString()
        };

        setRollbacks([rollbackIncident, ...rollbacks]);
        setDeployments(prev => prev.map(d => d.id === deployId ? { ...d, status: 'ROLLED_BACK' } : d));
        setReleases(prev => prev.map(r => r.id === releaseId ? { ...r, status: 'ROLLED_BACK' } : r));
        setPipelineState('ROLLED_BACK');

        setConsoleLogs(prev => [
          ...prev,
          { time: '14.00s', type: 'success', msg: `[SUCCESS] Rollback complete. Feign updated release status to ROLLED_BACK.` },
          { time: '14.50s', type: 'success', msg: `[SUCCESS] Stable version ${stableVersion} successfully restored as active in ${environment}.` },
          { time: '15.00s', type: 'info', msg: `[INFO] Kafka Event published: Topic 'rollback-triggered' -> ROLLBACK_TRIGGERED emitted.` }
        ]);

        triggerKafkaAlert('ROLLBACK_TRIGGERED', 'Smart Rollback Active: Restoring stable version!', 
          `CRITICAL: The deployment of version ${failedVersion} failed in ${environment}. Smart Rollback Engine has auto-triggered and successfully restored stable version: ${stableVersion}.`);

        showToast(`Smart Rollback complete! Restored stable version: ${stableVersion}`, 'warning');
        setActiveDeployment(null);

      }, 3000);

    } else {
      setConsoleLogs(prev => [
        ...prev,
        { time: '11.00s', type: 'failed', msg: `[ERROR] No previous successful deployment found in environment ${environment}.` },
        { time: '11.50s', type: 'failed', msg: `[CRITICAL] Automated rollback aborted. Manual operations required.` }
      ]);
      setReleases(prev => prev.map(r => r.id === releaseId ? { ...r, status: 'FAILED' } : r));
      setPipelineState('FAILED');
      showToast(`Rollback failed: No previous stable release in environment ${environment}!`, 'error');
      setActiveDeployment(null);
    }
  };

  // Mark alerts as read
  const handleMarkAsRead = (id) => {
    setAlerts(alerts.map(a => a.id === id ? { ...a, read: true } : a));
  };

  const unreadAlertsCount = alerts.filter(a => !a.read).length;

  // Render Login Screen if not logged in
  if (!token || !user) {
    return (
      <div className="login-wrapper">
        <button 
          onClick={() => setTheme(theme === 'light' ? 'dark' : 'light')} 
          className="btn-theme-toggle"
          title="Toggle Theme"
          style={{ position: 'absolute', top: '24px', right: '24px' }}
        >
          {theme === 'light' ? <Moon size={14} /> : <Sun size={14} />}
        </button>
        <div className="login-card">
          <div className="logo-container">
            <Layers size={48} className="logo-glow" />
            <h2>INFINITE OPS</h2>
            <p>Enterprise DevSecOps Orchestration</p>
          </div>
          <form onSubmit={handleLogin}>
            <div className="form-group">
              <label>Select Profile Principal</label>
              <select 
                value={usernameInput} 
                onChange={(e) => setUsernameInput(e.target.value)}
              >
                <option value="admin">Administrator (ADMIN, DEVOPS)</option>
                <option value="devops">DevOps Lead (DEVOPS_ENGINEER)</option>
                <option value="developer">Lead Developer (DEVELOPER)</option>
              </select>
            </div>
            <div className="form-group">
              <label>Security Password</label>
              <input 
                type="password" 
                value={passwordInput} 
                onChange={(e) => setPasswordInput(e.target.value)}
                placeholder="Enter password..."
              />
            </div>
            <button type="submit" className="btn-primary">Authenticate Cockpit</button>
          </form>
          <div className="demo-account-info" style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '6px' }}>
            <Lock size={12} style={{ color: 'var(--text-muted)' }} />
            <span>Demo Mode: Type <b>password</b> to log in.</span>
          </div>
        </div>
        {toast && (
          <div className={`alert-popup alert-${toast.type}`}>
            {toast.message}
          </div>
        )}
      </div>
    );
  }

  return (
    <div className="app-container">
      {/* Sidebar Navigation */}
      <div className="sidebar">
        <div>
          <div className="sidebar-header" style={{ justifyContent: 'space-between', width: '100%', display: 'flex', alignItems: 'center' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
              <Layers size={20} className="logo-glow" />
              <span className="sidebar-brand">INFINITEOPS</span>
            </div>
            <button 
              onClick={() => setTheme(theme === 'light' ? 'dark' : 'light')} 
              className="btn-theme-toggle"
              title="Toggle Theme"
            >
              {theme === 'light' ? <Moon size={13} /> : <Sun size={13} />}
            </button>
          </div>
          <ul className="menu-list">
            <li 
              className={`menu-item ${activeTab === 'dashboard' ? 'active' : ''}`}
              onClick={() => setActiveTab('dashboard')}
            >
              <Activity size={18} />
              Cockpit Command
            </li>
            <li 
              className={`menu-item ${activeTab === 'releases' ? 'active' : ''}`}
              onClick={() => setActiveTab('releases')}
            >
              <Layers size={18} />
              Release Manager
            </li>
            <li 
              className={`menu-item ${activeTab === 'deployments' ? 'active' : ''}`}
              onClick={() => setActiveTab('deployments')}
            >
              <Terminal size={18} />
              Deploy & Rollback
            </li>
            <li 
              className={`menu-item ${activeTab === 'observability' ? 'active' : ''}`}
              onClick={() => setActiveTab('observability')}
            >
              <Server size={18} />
              Observability
            </li>
          </ul>
        </div>

        <div className="sidebar-footer">
          <div className="user-profile-badge">
            <div className="user-avatar">
              {user && user.username ? user.username.charAt(0).toUpperCase() : '?'}
            </div>
            <div className="user-info">
              <span className="user-name">{user ? user.username : ''}</span>
              <span className="user-role">{user && user.roles ? user.roles[0] : ''}</span>
            </div>
          </div>
          <button onClick={handleLogout} className="btn-logout">
            <LogOut size={16} />
            Exit Platform
          </button>
        </div>
      </div>

      {/* Main Cockpit Panel */}
      <div className="main-content">
        
        {/* Toast Alert */}
        {toast && (
          <div className={`alert-popup alert-${toast.type}`}>
            {toast.message}
          </div>
        )}

        {/* Cockpit Command Dashboard Tab */}
        {activeTab === 'dashboard' && (
          <>
            <div className="content-header">
              <div className="content-title">
                <h1>DevSecOps Release Orchestration Cockpit</h1>
                <p>Enterprise release command center, service mesh discovery registry, and rollback alerts</p>
              </div>
              <div className="simulation-toggle-pane" style={{ display: 'flex', gap: '12px', alignItems: 'center' }}>
                <span style={{ fontSize: '12px', color: 'var(--text-muted)', fontWeight: '500' }}>Smart Rollback Failure Simulation:</span>
                <label className="switch">
                  <input 
                    type="checkbox" 
                    checked={simulateFailure} 
                    onChange={(e) => setSimulateFailure(e.target.checked)}
                  />
                  <span className="slider"></span>
                </label>
                <span style={{ fontSize: '11px', fontWeight: 'bold', color: simulateFailure ? '#ef4444' : '#10b981' }}>
                  {simulateFailure ? 'TRIGGER FAILURE' : 'STABLE RUNS'}
                </span>
              </div>
            </div>

            {/* Stat Counters */}
            <div className="cockpit-stats-grid">
              <div className="stat-card">
                <div className="stat-details">
                  <h3>Active Releases</h3>
                  <p>{releases.length}</p>
                </div>
                <div className="stat-icon icon-cyan">
                  <Layers size={22} />
                </div>
              </div>
              <div className="stat-card">
                <div className="stat-details">
                  <h3>Deployments Run</h3>
                  <p>{deployments.length}</p>
                </div>
                <div className="stat-icon icon-success">
                  <Play size={22} />
                </div>
              </div>
              <div className="stat-card">
                <div className="stat-details">
                  <h3>Rollback Remediations</h3>
                  <p>{rollbacks.length}</p>
                </div>
                <div className="stat-icon icon-warning">
                  <RefreshCw size={22} />
                </div>
              </div>
              <div className="stat-card">
                <div className="stat-details">
                  <h3>Kafka Alerts Drawer</h3>
                  <p>{unreadAlertsCount}</p>
                </div>
                <div className="stat-icon icon-danger">
                  <Bell size={22} />
                </div>
              </div>
            </div>

            {/* Two Columns Grid */}
            <div className="dashboard-grid">
              
              {/* Left Column: Recent Releases */}
              <div>
                <div className="panel-card">
                  <div className="panel-header">
                    <h2>
                      <Layers size={20} className="logo-glow" />
                      Approved Releases Queue
                    </h2>
                    <span style={{ fontSize: '12px', color: 'var(--text-muted)' }}>Ready for deployment</span>
                  </div>
                  <div className="data-table-container">
                    <table className="data-table">
                      <thead>
                        <tr>
                          <th>Version</th>
                          <th>Environment</th>
                          <th>Status</th>
                          <th>Requested By</th>
                          <th>Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        {releases.filter(r => r.status === 'APPROVED').map(release => (
                          <tr key={release.id}>
                            <td style={{ fontWeight: 'bold', color: 'var(--primary-cyan)' }}>{release.version}</td>
                            <td>{release.targetEnvironment}</td>
                            <td><span className="badge badge-approved">{release.status}</span></td>
                            <td>{release.createdBy}</td>
                            <td>
                              {user && user.roles && (user.roles.includes('DEVOPS_ENGINEER') || user.roles.includes('ADMIN')) ? (
                                <button 
                                  onClick={() => startDeploymentPipeline(release)}
                                  className="btn-primary" 
                                  style={{ padding: '6px 12px', fontSize: '11px', width: 'auto', marginTop: 0 }}
                                >
                                  Trigger Deploy
                                </button>
                              ) : (
                                <span style={{ color: 'var(--text-disabled)', fontSize: '12px' }}>DevOps Only</span>
                              )}
                            </td>
                          </tr>
                        ))}
                        {releases.filter(r => r.status === 'APPROVED').length === 0 && (
                          <tr>
                            <td colSpan="5" style={{ textAlign: 'center', color: 'var(--text-disabled)', padding: '20px' }}>
                              No approved releases currently waiting in deployment queue. Create and approve a new release first!
                            </td>
                          </tr>
                        )}
                      </tbody>
                    </table>
                  </div>
                </div>

                {/* Rollback history list */}
                <div className="panel-card">
                  <div className="panel-header">
                    <h2>
                      <RefreshCw size={20} style={{ color: '#a29bfe' }} />
                      Smart Rollback Engine Incident Logs
                    </h2>
                  </div>
                  <div className="data-table-container">
                    <table className="data-table">
                      <thead>
                        <tr>
                          <th>Failed Version</th>
                          <th>Restored Stable</th>
                          <th>Trigger Reason</th>
                          <th>Timestamp</th>
                        </tr>
                      </thead>
                      <tbody>
                        {rollbacks.map(rb => (
                          <tr key={rb.id}>
                            <td style={{ color: '#ff4d6d', fontWeight: 'bold' }}>{rb.failedVersion}</td>
                            <td style={{ color: '#05c46b', fontWeight: 'bold' }}>{rb.restoredVersion}</td>
                            <td style={{ fontSize: '12px' }}>{rb.triggerReason}</td>
                            <td>{new Date(rb.triggeredAt).toLocaleTimeString()}</td>
                          </tr>
                        ))}
                        {rollbacks.length === 0 && (
                          <tr>
                            <td colSpan="4" style={{ textAlign: 'center', color: 'var(--text-disabled)', padding: '20px' }}>
                              No incident rollbacks triggered. System is stable.
                            </td>
                          </tr>
                        )}
                      </tbody>
                    </table>
                  </div>
                </div>
              </div>

              {/* Right Column: Alerts drawer */}
              <div>
                <div className="panel-card" style={{ height: '100%' }}>
                  <div className="panel-header">
                    <h2>
                      <Bell size={20} className="logo-glow" />
                      Kafka Event Streams
                    </h2>
                    {unreadAlertsCount > 0 && (
                      <span className="badge badge-failed">{unreadAlertsCount} Unread</span>
                    )}
                  </div>
                  <div className="drawer-notifications">
                    {alerts.map(alert => (
                      <div 
                        key={alert.id} 
                        className={`notif-item ${!alert.read ? 'unread' : ''} ${alert.type === 'DEPLOYMENT_FAILED' ? 'failed' : ''} ${alert.type === 'ROLLBACK_TRIGGERED' ? 'rollback' : ''} ${expandedAlertId === alert.id ? 'expanded' : ''}`}
                        onClick={() => {
                          setExpandedAlertId(expandedAlertId === alert.id ? null : alert.id);
                          handleMarkAsRead(alert.id);
                        }}
                      >
                        <div className="notif-header">
                          <span className="notif-title">{alert.title}</span>
                          <span className="notif-time">{new Date(alert.timestamp).toLocaleTimeString()}</span>
                        </div>
                        {expandedAlertId === alert.id && (
                          <div className="notif-body" style={{ marginTop: '6px', animation: 'slideIn 0.2s ease' }}>{alert.message}</div>
                        )}
                        {!alert.read && (
                          <div style={{
                            position: 'absolute', top: '8px', right: '8px', width: '6px', height: '6px',
                            borderRadius: '50%', backgroundColor: 'var(--primary-cyan)', boxShadow: '0 0 5px var(--primary-cyan)'
                          }}></div>
                        )}
                      </div>
                    ))}
                  </div>
                </div>
              </div>

            </div>
          </>
        )}

        {/* Release Manager Tab */}
        {activeTab === 'releases' && (
          <>
            <div className="content-header">
              <div className="content-title">
                <h1>Platform Releases & Lifecycle Management</h1>
                <p>Register new releases, submit pipelines, and authorize promotions</p>
              </div>
              {user && user.roles && (user.roles.includes('DEVELOPER') || user.roles.includes('ADMIN')) ? (
                <button 
                  onClick={() => setShowCreateModal(true)}
                  className="btn-primary" 
                  style={{ width: 'auto', display: 'flex', alignItems: 'center', gap: '8px', marginTop: 0 }}
                >
                  <Plus size={18} />
                  Draft New Release
                </button>
              ) : (
                <span style={{ fontSize: '11px', color: 'var(--text-disabled)', alignSelf: 'center' }}>View Only (Developer profile required to draft)</span>
              )}
            </div>

            <div className="panel-card">
              <div className="data-table-container">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Version</th>
                      <th>Description</th>
                      <th>Target Environment</th>
                      <th>Status State</th>
                      <th>Created By</th>
                      <th>Approved By</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {releases.map(release => (
                      <tr key={release.id}>
                        <td style={{ fontWeight: 'bold', color: 'var(--primary-cyan)', fontSize: '14px' }}>{release.version}</td>
                        <td style={{ color: 'var(--text-muted)' }}>{release.description}</td>
                        <td>{release.targetEnvironment}</td>
                        <td>
                          <span className={`badge badge-${release.status.toLowerCase().replace('_', '')}`}>
                            {release.status}
                          </span>
                        </td>
                        <td>{release.createdBy}</td>
                        <td>{release.approvedBy || '-'}</td>
                        <td>
                          {release.status === 'DRAFT' && (
                            <button 
                              onClick={() => handleSubmitRelease(release.id)}
                              className="btn-secondary" 
                              style={{ padding: '4px 10px', fontSize: '11px' }}
                            >
                              Submit
                            </button>
                          )}
                          {release.status === 'READY' && (
                            user && user.roles && (user.roles.includes('ADMIN') || user.roles.includes('DEVOPS_ENGINEER')) ? (
                              <button 
                                onClick={() => handleApproveRelease(release.id)}
                                className="btn-primary" 
                                style={{ padding: '4px 10px', fontSize: '11px', width: 'auto', marginTop: 0 }}
                              >
                                Approve
                              </button>
                            ) : (
                              <span style={{ color: 'var(--text-disabled)', fontSize: '11px' }}>Awaiting Admin</span>
                            )
                          )}
                          {release.status === 'APPROVED' && (
                            <span style={{ color: '#05c46b', fontSize: '11px', fontWeight: 'bold' }}>Ready to Deploy</span>
                          )}
                          {release.status === 'DEPLOYED' && (
                            <span style={{ color: '#00f2fe', fontSize: '11px', fontWeight: 'bold' }}>Active in {release.targetEnvironment}</span>
                          )}
                          {release.status === 'ROLLED_BACK' && (
                            <span style={{ color: '#a29bfe', fontSize: '11px', fontWeight: 'bold' }}>Rolled Back</span>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </>
        )}

        {/* Deployment Terminal Console Tab */}
        {activeTab === 'deployments' && (
          !isDevOpsOrAdmin ? (
            <>
              <div className="content-header">
                <div className="content-title">
                  <h1>DevSecOps Simulated Deployment Console</h1>
                  <p>Monitor live container orchestration stages, Feign triggers, and automated rollback scripts</p>
                </div>
              </div>
              <div className="panel-card" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', padding: '60px 20px', textAlign: 'center' }}>
                <Shield size={48} style={{ color: '#ef4444', marginBottom: '15px' }} />
                <h2 style={{ fontSize: '15px', fontWeight: '700', marginBottom: '8px' }}>Security Boundary: DevOps Only</h2>
                <p style={{ fontSize: '12px', color: 'var(--text-muted)', maxWidth: '380px', lineHeight: '1.6' }}>
                  Your profile (<b>{user.username.toUpperCase()}</b> / {user.roles[0]}) does not possess downstage container authorization. Access to active pipeline terminals requires `DEVOPS_ENGINEER` or `ADMIN` roles.
                </p>
              </div>
            </>
          ) : (
            <>
              <div className="content-header">
                <div className="content-title">
                  <h1>DevSecOps Simulated Deployment Console</h1>
                  <p>Monitor live container orchestration stages, Feign triggers, and automated rollback scripts</p>
                </div>
              </div>

              {/* Dynamic CI/CD Pipeline Stage Visualizer */}
              {pipelineState !== 'IDLE' && (
                <div className="pipeline-visualizer">
                  <div className="pipeline-track">
                    <div 
                      className="pipeline-track-fill" 
                      style={{ 
                        width: `${pipelineState === 'SUCCESS' ? 100 : pipelineState === 'FAILED' ? 60 : pipelineState === 'ROLLING_BACK' || pipelineState === 'ROLLED_BACK' ? 60 : (activeStage * 20 + 10)}%`,
                        backgroundColor: pipelineState === 'FAILED' ? '#ef4444' : pipelineState === 'ROLLING_BACK' || pipelineState === 'ROLLED_BACK' ? '#818cf8' : 'var(--primary-blue)'
                      }}
                    ></div>
                  </div>
                  
                  {['Pre-check', 'Artifacts', 'Config Mapping', 'Provisioning', 'Health Check'].map((name, idx) => {
                    let stepClass = '';
                    if (pipelineState === 'SUCCESS') {
                      stepClass = 'completed';
                    } else if (pipelineState === 'FAILED' && idx === 3) {
                      stepClass = 'failed';
                    } else if ((pipelineState === 'ROLLING_BACK' || pipelineState === 'ROLLED_BACK') && idx === 3) {
                      stepClass = 'rollback';
                    } else if (idx < activeStage) {
                      stepClass = 'completed';
                    } else if (idx === activeStage) {
                      stepClass = 'active';
                    }
                    
                    return (
                      <div key={idx} className={`pipeline-step ${stepClass}`}>
                        <div className="step-node">
                          {stepClass === 'completed' ? '✓' : stepClass === 'failed' ? '✗' : stepClass === 'rollback' ? '↺' : idx + 1}
                        </div>
                        <span className="step-label">{name}</span>
                      </div>
                    );
                  })}
                </div>
              )}

              <div className="dashboard-grid" style={{ gridTemplateColumns: '1fr' }}>
                <div className="panel-card">
                  <div className="panel-header">
                    <h2>
                      <Terminal size={20} className="logo-glow" />
                      Active Pipeline Terminal Outputs
                    </h2>
                    {activeDeployment ? (
                      <span className="badge badge-running">RUNNING: {activeDeployment.version}</span>
                    ) : (
                      <span style={{ fontSize: '12px', color: 'var(--text-disabled)' }}>Pipeline Idle</span>
                    )}
                  </div>

                  <div className="console-wrapper">
                    {consoleLogs.map((log, index) => (
                      <div key={index} className="console-line">
                        <span className="console-timestamp">[{log.time}]</span>
                        <span className={`console-${log.type}`}>{log.msg}</span>
                      </div>
                    ))}
                    <div ref={consoleBottomRef} />
                  </div>
                </div>
              </div>

              {/* List recent deployments */}
              <div className="panel-card">
                <div className="panel-header">
                  <h2>Pipeline Run History</h2>
                </div>
                <div className="data-table-container">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Pipeline ID</th>
                        <th>Version</th>
                        <th>Environment</th>
                        <th>Triggered By</th>
                        <th>State Status</th>
                        <th>Triggered At</th>
                      </tr>
                    </thead>
                    <tbody>
                      {deployments.map(d => (
                        <tr key={d.id}>
                          <td>{d.id}</td>
                          <td style={{ fontWeight: 'bold', color: 'var(--primary-cyan)' }}>{d.version}</td>
                          <td>{d.environment}</td>
                          <td>{d.triggeredBy}</td>
                          <td>
                            <span className={`badge badge-${d.status.toLowerCase()}`}>
                              {d.status}
                            </span>
                          </td>
                          <td>{new Date(d.triggeredAt).toLocaleTimeString()}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </>
          )
        )}

        {/* Service Observability Tab */}
        {activeTab === 'observability' && (
          !isDevOpsOrAdmin ? (
            <>
              <div className="content-header">
                <div className="content-title">
                  <h1>Eureka Discovery Mesh & Observability Topology</h1>
                  <p>Interactive service registry map, live HTTP requests telemetry, and actuator JVM metrics</p>
                </div>
              </div>
              <div className="panel-card" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', padding: '60px 20px', textAlign: 'center' }}>
                <Shield size={48} style={{ color: '#ef4444', marginBottom: '15px' }} />
                <h2 style={{ fontSize: '15px', fontWeight: '700', marginBottom: '8px' }}>Access Denied: Systems Telemetry Restricted</h2>
                <p style={{ fontSize: '12px', color: 'var(--text-muted)', maxWidth: '380px', lineHeight: '1.6' }}>
                  Discovery mesh topological routing and Spring Boot Actuator scrapes are restricted to systems administrators. Please authenticate as an Administrator or DevOps Lead to audit service meshes.
                </p>
              </div>
            </>
          ) : (
            <>
              <div className="content-header">
                <div className="content-title">
                  <h1>Eureka Discovery Mesh & Observability Topology</h1>
                  <p>Interactive service registry map, live HTTP requests telemetry, and actuator JVM metrics</p>
                </div>
              </div>

              <div className="mesh-container">
                
                {/* Left Column: Interactive Mesh Graph */}
                <div className="mesh-grid">
                  <div style={{ display: 'flex', alignItems: 'center', gap: '6px', fontSize: '11px', fontWeight: '500', color: 'var(--text-muted)', marginBottom: '8px' }}>
                    <Info size={13} style={{ color: 'var(--primary-blue)', flexShrink: 0 }} />
                    <span>Interactive distributed systems topology. Click a service node below to audit configurations:</span>
                  </div>
                  
                  {/* Row 1: Edge Router */}
                  <div className="mesh-row">
                    {EUREKA_MOCK_SERVICES.filter(s => s.name === 'api-gateway' || s.name === 'auth-service').map(s => (
                      <div 
                        key={s.name} 
                        className={`mesh-node ${selectedNode.name === s.name ? 'active' : ''}`}
                        onClick={() => setSelectedNode(s)}
                      >
                        <span className="node-status-dot"></span>
                        <div className="node-name">{s.name}</div>
                        <div className="node-port">Port: {s.port}</div>
                      </div>
                    ))}
                  </div>

                  {/* Vertical flow divider */}
                  <div className="mesh-divider"></div>

                  {/* Row 2: Core Orchestrators & Eureka Registry */}
                  <div className="mesh-row">
                    {EUREKA_MOCK_SERVICES.filter(s => s.name === 'discovery-server' || s.name === 'config-server' || s.name === 'release-service' || s.name === 'deployment-service').map(s => (
                      <div 
                        key={s.name} 
                        className={`mesh-node ${selectedNode.name === s.name ? 'active' : ''}`}
                        onClick={() => setSelectedNode(s)}
                      >
                        <span className="node-status-dot"></span>
                        <div className="node-name">{s.name}</div>
                        <div className="node-port">Port: {s.port}</div>
                      </div>
                    ))}
                  </div>

                  {/* Vertical flow divider */}
                  <div className="mesh-divider"></div>

                  {/* Row 3: Event Consumers & Auditing Compliance */}
                  <div className="mesh-row">
                    {EUREKA_MOCK_SERVICES.filter(s => s.name === 'notification-service' || s.name === 'audit-service').map(s => (
                      <div 
                        key={s.name} 
                        className={`mesh-node ${selectedNode.name === s.name ? 'active' : ''}`}
                        onClick={() => setSelectedNode(s)}
                      >
                        <span className="node-status-dot"></span>
                        <div className="node-name">{s.name}</div>
                        <div className="node-port">Port: {s.port}</div>
                      </div>
                    ))}
                  </div>
                </div>

                {/* Right Column: Node Inspector panel */}
                <div className="inspector-panel">
                  <div className="inspector-header">
                    <h3 style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
                      <Server size={14} style={{ color: 'var(--primary-blue)', flexShrink: 0 }} />
                      Service Node Inspector
                    </h3>
                    <div style={{ fontSize: '13px', fontWeight: '700', color: 'var(--text-primary)', marginTop: '6px', textTransform: 'uppercase' }}>
                      {selectedNode.name}
                    </div>
                    <p>{selectedNode.role}</p>
                  </div>

                  <div className="inspector-metrics-grid">
                    <div className="inspector-metric-box">
                      <h5>API Service Port</h5>
                      <p>:{selectedNode.port}</p>
                    </div>
                    <div className="inspector-metric-box">
                      <h5>JVM Heap Alloc</h5>
                      <p>{selectedNode.heap}</p>
                    </div>
                    <div className="inspector-metric-box">
                      <h5>Active DB Name</h5>
                      <p style={{ fontSize: '9px', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>{selectedNode.db}</p>
                    </div>
                    <div className="inspector-metric-box">
                      <h5>Flyway Schema</h5>
                      <p style={{ fontSize: '8px', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }} title={selectedNode.schema}>
                        {selectedNode.schema}
                      </p>
                    </div>
                    <div className="inspector-metric-box">
                      <h5>OTel Trace Rate</h5>
                      <p>{selectedNode.trace}</p>
                    </div>
                    <div className="inspector-metric-box">
                      <h5>Tomcat Threads</h5>
                      <p>{selectedNode.threads}</p>
                    </div>
                  </div>

                  {/* Dynamic Telemetry wave SVG chart */}
                  <div style={{ marginTop: '5px' }}>
                    <h5 style={{ fontSize: '8px', textTransform: 'uppercase', color: 'var(--text-muted)', fontWeight: '600', marginBottom: '4px' }}>
                      📈 Downstream API Request Frequency (Actuator spans)
                    </h5>
                    <div className="telemetry-wave-container">
                      <svg className="telemetry-wave-svg" viewBox="0 0 100 30" preserveAspectRatio="none">
                        <defs>
                          <linearGradient id="waveGrad" x1="0" y1="0" x2="0" y2="1">
                            <stop offset="0%" stopColor="var(--primary-blue)" stopOpacity="0.3" />
                            <stop offset="100%" stopColor="var(--primary-blue)" stopOpacity="0" />
                          </linearGradient>
                        </defs>
                        <path 
                          d="M0 25 C10 12, 20 8, 30 18 C40 28, 50 15, 60 10 C70 5, 80 20, 90 12 C95 8, 100 5, 100 5 L100 30 L0 30 Z" 
                          fill="url(#waveGrad)" 
                        />
                        <path 
                          d="M0 25 C10 12, 20 8, 30 18 C40 28, 50 15, 60 10 C70 5, 80 20, 90 12 C95 8, 100 5, 100 5" 
                          fill="none" 
                          stroke="var(--primary-blue)" 
                          strokeWidth="0.75" 
                        />
                      </svg>
                    </div>
                  </div>

                  {/* Circuit Breaker Status bar */}
                  <div style={{ borderTop: '1px solid var(--border-color)', paddingTop: '12px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <div style={{ display: 'flex', flexDirection: 'column' }}>
                      <span style={{ fontSize: '8px', textTransform: 'uppercase', color: 'var(--text-disabled)', fontWeight: '700' }}>Resilience4j Circuit Breaker</span>
                      <span style={{ fontSize: '10px', color: 'var(--text-muted)' }}>Status: <b style={{ color: '#10b981' }}>CLOSED</b></span>
                    </div>
                    <span className="badge badge-success" style={{ fontSize: '8px' }}>Active CB1</span>
                  </div>
                </div>

              </div>
            </>
          )
        )}

      </div>

      {/* Draft New Release Modal Form */}
      {showCreateModal && (
        <div className="modal-overlay">
          <div className="modal-content">
            <div className="modal-header">
              <h3>Draft New Software Release</h3>
              <button onClick={() => setShowCreateModal(false)} className="btn-close">Close</button>
            </div>
            <form onSubmit={handleCreateRelease}>
              <div className="form-group">
                <label>Release Version</label>
                <input 
                  type="text" 
                  value={newVersion}
                  onChange={(e) => setNewVersion(e.target.value)}
                  placeholder="e.g. v1.5.0"
                  required
                />
              </div>
              <div className="form-group">
                <label>Release Description</label>
                <input 
                  type="text" 
                  value={newDescription}
                  onChange={(e) => setNewDescription(e.target.value)}
                  placeholder="Describe patch details..."
                  required
                />
              </div>
              <div className="form-group">
                <label>Target Launch Environment</label>
                <select 
                  value={newEnv} 
                  onChange={(e) => setNewEnv(e.target.value)}
                >
                  <option value="DEV">DEV (Local Playground)</option>
                  <option value="QA">QA (Integration testing)</option>
                  <option value="STAGING">STAGING (Pre-production)</option>
                  <option value="PROD">PROD (Production mesh)</option>
                </select>
              </div>
              <div className="modal-footer">
                <button type="button" onClick={() => setShowCreateModal(false)} className="btn-secondary">Cancel</button>
                <button type="submit" className="btn-primary" style={{ width: 'auto', marginTop: 0 }}>Register Release</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default App;
