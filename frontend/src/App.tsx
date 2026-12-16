import { FormEvent, useCallback, useEffect, useMemo, useState, type CSSProperties } from 'react';
import { apiRequest, registerAccount, type Credentials } from './lib/api';
import TrackerPage from './TrackerPage';
import { LiveWorkoutPage, ProductivityPage } from './ProductivityPages';

type User = { id: number; firstName: string; lastName: string; email: string };
type Profile = {
  dailyCalorieTarget?: number;
  dailyProteinTargetGrams?: number;
  dailyWaterTargetMl?: number;
  targetWeightKg?: number;
  preferredWeightUnit?: 'KG' | 'LB';
  timeZone?: string;
};
type Reminder = { id: number; title: string; scheduledAt?: string; type?: string };
type Dashboard = {
  date: string; wakeUpTime?: string; sleepDurationMinutes?: number;
  currentWeightKg?: number; caloriesConsumed?: number; caloriesRemaining?: number;
  proteinConsumedGrams?: number; proteinRemainingGrams?: number; waterConsumedMl?: number;
  waterRemainingMl?: number; workoutCount?: number; workoutDurationSeconds?: number;
  completedHabits?: string[]; pendingHabits?: string[]; productivityHours?: number;
  dailyNotes?: string; upcomingReminders?: Reminder[];
};
type Notice = { text: string; kind: 'error' | 'success' };
const dateToday = () => {
  const date = new Date();
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
};
function getSavedTheme() {
  try {
    const saved = window.localStorage.getItem('myroutine-theme');
    return saved ? saved === 'dark' : Boolean(window.matchMedia?.('(prefers-color-scheme: dark)').matches);
  }
  catch { return false; }
}

function Icon({ name, size = 19 }: { name: string; size?: number }) {
  const paths: Record<string, string> = {
    home: 'M3 10.5 12 3l9 7.5M5 9v11h14V9M9 20v-6h6v6',
    routine: 'M12 8v4l3 2m6-2a9 9 0 1 1-18 0 9 9 0 0 1 18 0Z',
    nutrition: 'M12 22c4.4-3 6-7 6-12-4 0-7 2-9 6-1-5 1-9 6-12-6 0-12 4-12 11 0 4 4 7 9 7Z',
    workout: 'm6 5 12 14M4 8l4-4m8 16 4-4M3 11l8-8m2 18 8-8',
    weight: 'M4 19h16M6 16l3-4 3 2 6-8m0 0h-5m5 0v5',
    water: 'M12 3s7 8 7 12a7 7 0 1 1-14 0c0-4 7-12 7-12Z',
    habits: 'm5 12 4 4L19 6',
    analytics: 'M4 19V5m0 14h17M8 15l3-4 3 2 5-7',
    calendar: 'M4 6h16v15H4zM8 3v6m8-6v6M4 11h16',
    settings: 'M12 8a4 4 0 1 0 0 8 4 4 0 0 0 0-8Zm0-6v3m0 14v3M4.2 4.2l2.1 2.1m9.4 9.4 2.1 2.1M2 12h3m14 0h3M4.2 19.8l2.1-2.1m9.4-9.4 2.1-2.1',
    plus: 'M12 5v14m-7-7h14',
    sun: 'M12 3v2m0 14v2M3 12h2m14 0h2M5.6 5.6 7 7m10 10 1.4 1.4M18.4 5.6 17 7M7 17l-1.4 1.4M16 12a4 4 0 1 1-8 0 4 4 0 0 1 8 0Z',
    moon: 'M20.5 14A8.5 8.5 0 0 1 10 3.5 8.5 8.5 0 1 0 20.5 14Z',
    logout: 'M10 17l5-5-5-5m5 5H3m9-9h7a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-7',
    chevron: 'm9 18 6-6-6-6',
  };
  return <svg aria-hidden="true" width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round"><path d={paths[name] || paths.home} /></svg>;
}

function Onboarding({ credentials, onComplete }: { credentials: Credentials; onComplete: () => void }) {
  const [step, setStep] = useState(0);
  const [values, setValues] = useState<Record<string, string>>({ timeZone: Intl.DateTimeFormat().resolvedOptions().timeZone, preferredWeightUnit: 'KG' });
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const update = (key: string, value: string) => setValues((current) => ({ ...current, [key]: value }));
  async function save(skip = false) {
    setSaving(true); setError('');
    const payload: Record<string, string | number> = {};
    payload.timeZone = values.timeZone || Intl.DateTimeFormat().resolvedOptions().timeZone;
    if (!skip) Object.entries(values).forEach(([key, value]) => {
      if (!value) return;
      payload[key] = ['heightCm', 'startingWeightKg', 'targetWeightKg', 'dailyProteinTargetGrams', 'dailyWaterTargetMl'].includes(key) ? Number(value) : key === 'dailyCalorieTarget' ? Number(value) : value;
    });
    try { await apiRequest('/onboarding', credentials, { method: 'PUT', body: JSON.stringify(payload) }); onComplete(); }
    catch (failure) { setError(failure instanceof Error ? failure.message : 'Could not save your profile.'); }
    finally { setSaving(false); }
  }
  const field = (key: string, label: string, type = 'number', extra: Record<string, string> = {}) => <label>{label}<input type={type} value={values[key] || ''} onChange={(event) => update(key, event.target.value)} {...extra} /></label>;
  return <div className="onboarding-page"><a className="brand" href="#home"><span className="brand-mark"><Icon name="nutrition" size={22} /></span>myroutine</a><main className="onboarding-card"><span className="eyebrow">A FEW DETAILS, IF YOU LIKE</span><div className="onboarding-progress"><span style={{ width: `${(step + 1) * 33.333}%` }} /></div><div className="step-label">STEP {step + 1} OF 3</div>
    {step === 0 && <><h1>Let’s start with you.</h1><p className="muted">You can leave anything blank and update it later.</p><div className="onboarding-fields">{field('dateOfBirth', 'Date of birth', 'date')}<label>Gender <select value={values.gender || ''} onChange={(e) => update('gender', e.target.value)}><option value="">Prefer not to say</option><option value="FEMALE">Female</option><option value="MALE">Male</option><option value="OTHER">Other</option></select></label></div></>}
    {step === 1 && <><h1>Your starting point.</h1><p className="muted">Your entries stay yours. Measurements are optional.</p><div className="onboarding-fields two">{field('heightCm', 'Height (cm)', 'number', { min: '1', step: 'any' })}{field('startingWeightKg', 'Current weight (kg)', 'number', { min: '1', step: 'any' })}{field('targetWeightKg', 'Target weight (kg)', 'number', { min: '1', step: 'any' })}<label>Preferred unit <select value={values.preferredWeightUnit} onChange={(e) => update('preferredWeightUnit', e.target.value)}><option value="KG">Kilograms</option><option value="LB">Pounds</option></select></label></div></>}
    {step === 2 && <><h1>What matters to you?</h1><p className="muted">Choose a direction and set any daily targets you already know.</p><div className="onboarding-fields two"><label>Fitness goal <select value={values.fitnessGoal || ''} onChange={(e) => update('fitnessGoal', e.target.value)}><option value="">Choose later</option><option value="LOSE_WEIGHT">Lose weight</option><option value="BUILD_MUSCLE">Build muscle</option><option value="GAIN_WEIGHT">Gain weight</option><option value="MAINTAIN_WEIGHT">Maintain weight</option><option value="IMPROVE_FITNESS">General fitness</option></select></label><label>Activity level <select value={values.activityLevel || ''} onChange={(e) => update('activityLevel', e.target.value)}><option value="">Choose later</option><option value="SEDENTARY">Mostly sitting</option><option value="LIGHT">Light activity</option><option value="MODERATE">Moderately active</option><option value="ACTIVE">Very active</option><option value="VERY_ACTIVE">Extremely active</option></select></label>{field('dailyCalorieTarget', 'Calorie goal (kcal)', 'number', { min: '1' })}{field('dailyProteinTargetGrams', 'Protein goal (g)', 'number', { min: '1', step: 'any' })}{field('dailyWaterTargetMl', 'Water goal (ml)', 'number', { min: '1', step: 'any' })}</div></>}
    {error && <div role="alert" className="notice error">{error}</div>}<div className="onboarding-actions">{step > 0 && <button className="secondary-button" onClick={() => setStep(step - 1)}>Back</button>}<button className="skip-button" disabled={saving} onClick={() => void save(true)}>Skip for now</button>{step < 2 ? <button className="primary-button" onClick={() => setStep(step + 1)}>Continue <Icon name="chevron" size={16} /></button> : <button className="primary-button" disabled={saving} onClick={() => void save()}>{saving ? 'Saving…' : 'Finish setup'}</button>}</div></main><p className="onboarding-foot">Your profile can be updated any time.</p></div>;
}

function App() {
  const [credentials, setCredentials] = useState<Credentials | null>(null);
  const [user, setUser] = useState<User | null>(null);
  const [profile, setProfile] = useState<Profile | null>(null);
  const [dashboard, setDashboard] = useState<Dashboard | null>(null);
  const [selectedDate, setSelectedDate] = useState(dateToday);
  const [loading, setLoading] = useState(false);
  const [notice, setNotice] = useState<Notice | null>(null);
  const [authMode, setAuthMode] = useState<'login' | 'register'>('login');
  const [showPassword, setShowPassword] = useState(false);
  const [dark, setDark] = useState(getSavedTheme);
  const [mobileNav, setMobileNav] = useState(false);
  const [activePage, setActivePage] = useState('Overview');
  const [quickOpen, setQuickOpen] = useState(false);
  const [quickType, setQuickType] = useState<'water' | 'weight'>('water');
  const [amount, setAmount] = useState('250');

  useEffect(() => {
    document.documentElement.classList.toggle('dark', dark);
    try { window.localStorage.setItem('myroutine-theme', dark ? 'dark' : 'light'); } catch { /* Keep the theme for this page session. */ }
  }, [dark]);

  const refresh = useCallback(async (auth: Credentials, day = selectedDate) => {
    setLoading(true);
    try {
      const [account, today, settings] = await Promise.all([
        apiRequest<User>('/users/me', auth),
        apiRequest<Dashboard>(`/dashboard?date=${day}`, auth),
        apiRequest<Profile>('/profile', auth).catch(() => null),
      ]);
      setUser(account); setDashboard(today); setProfile(settings); setNotice(null);
    } catch (error) {
      const message = error instanceof Error ? error.message : 'Could not load your account.';
      if (message.includes('session has expired')) signOut();
      setNotice({ text: message, kind: 'error' });
    } finally { setLoading(false); }
  }, [selectedDate]);

  useEffect(() => { if (credentials) void refresh(credentials); }, [credentials, refresh]);

  function signOut() {
    setCredentials(null); setUser(null); setDashboard(null); setProfile(null);
  }

  async function submitAuth(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    const email = String(data.get('email')).trim().toLowerCase();
    const password = String(data.get('password'));
    if (authMode === 'register') {
      const firstName = String(data.get('firstName')).trim(); const lastName = String(data.get('lastName')).trim();
      if (new TextEncoder().encode(password).length < 12 || password.length > 72) {
        setNotice({ text: 'Use a password between 12 and 72 UTF-8 bytes.', kind: 'error' }); return;
      }
      try {
        await registerAccount({ firstName, lastName, email, password });
        const auth = { email, password }; setCredentials(auth);
        setNotice({ text: 'Your account is ready. Add a few details in Settings to personalize your goals.', kind: 'success' });
      } catch (error) { setNotice({ text: error instanceof Error ? error.message : 'Registration failed.', kind: 'error' }); }
      return;
    }
    const auth = { email, password };
    try {
      await apiRequest<User>('/users/me', auth);
      setCredentials(auth);
    } catch { setNotice({ text: 'That email and password combination did not work.', kind: 'error' }); }
  }

  async function quickAdd(event: FormEvent<HTMLFormElement>) {
    event.preventDefault(); if (!credentials) return;
    const numericAmount = Number(amount);
    const path = quickType === 'water' ? '/water-entries' : '/weight-entries';
    const payload = quickType === 'water'
      ? { amount: numericAmount, unit: 'ML', consumedAt: zonedNoonIso(selectedDate, profile?.timeZone) }
      : { date: selectedDate, weight: numericAmount, unit: profile?.preferredWeightUnit || 'KG' };
    try {
      await apiRequest(path, credentials, { method: 'POST', body: JSON.stringify(payload) });
      setQuickOpen(false); setNotice({ text: quickType === 'water' ? 'Water logged.' : 'Weight saved.', kind: 'success' });
      await refresh(credentials);
    } catch (error) { setNotice({ text: error instanceof Error ? error.message : 'Could not save entry.', kind: 'error' }); }
  }

  const greeting = useMemo(() => {
    const hour = new Date().getHours(); return hour < 12 ? 'Good morning' : hour < 18 ? 'Good afternoon' : 'Good evening';
  }, []);

  if (!credentials || !user) return <div className="auth-page">
    <div className="auth-aside">
      <a className="brand" href="#home"><span className="brand-mark"><Icon name="nutrition" size={22} /></span>myroutine</a>
      <div className="auth-message"><span className="eyebrow">A LITTLE PROGRESS, EVERY DAY</span><h1>Make room for<br /><em>yourself.</em></h1><p>Movement, nourishment, and the small rituals that make a day feel like yours.</p></div>
      <div className="aside-bottom"><span>Private by design.</span><span>Built for real life.</span></div>
    </div>
    <main className="auth-main"><button className="theme-button auth-theme" onClick={() => setDark(!dark)} aria-label={`Switch to ${dark ? 'light' : 'dark'} theme`}><Icon name={dark ? 'sun' : 'moon'} /></button>
      <form className="auth-form" onSubmit={submitAuth}>
        <span className="eyebrow">{authMode === 'login' ? 'WELCOME BACK' : 'YOUR NEXT CHAPTER'}</span>
        <h2>{authMode === 'login' ? 'Sign in to MyRoutine' : 'Create your account'}</h2>
        <p className="muted">{authMode === 'login' ? 'Pick up where you left off.' : 'A calmer way to care for the whole you.'}</p>
        {authMode === 'register' && <div className="form-row"><label>First name<input name="firstName" autoComplete="given-name" required maxLength={50} /></label><label>Last name<input name="lastName" autoComplete="family-name" required maxLength={50} /></label></div>}
        <label>Email address<input type="email" name="email" autoComplete="email" required maxLength={254} /></label>
        <label>Password<span className="password-field"><input type={showPassword ? 'text' : 'password'} name="password" autoComplete={authMode === 'login' ? 'current-password' : 'new-password'} required /><button type="button" onClick={() => setShowPassword(!showPassword)}>{showPassword ? 'Hide' : 'Show'}</button></span></label>
        {authMode === 'register' && <small className="hint">At least 12 characters. Your credentials stay in this browser session only.</small>}
        {notice && <div className={`notice ${notice.kind}`} role="alert">{notice.text}</div>}
        <button className="primary-button full" type="submit">{authMode === 'login' ? 'Sign in' : 'Create account'}<Icon name="chevron" size={16} /></button>
        <p className="auth-switch">{authMode === 'login' ? 'New to MyRoutine?' : 'Already have an account?'} <button type="button" onClick={() => { setAuthMode(authMode === 'login' ? 'register' : 'login'); setNotice(null); }}>{authMode === 'login' ? 'Create an account' : 'Sign in'}</button></p>
        <p className="auth-foot">Your health data belongs to you. MyRoutine runs on your local server.</p>
      </form>
    </main>
  </div>;

  if (!profile) return <Onboarding credentials={credentials} onComplete={() => { void refresh(credentials); setNotice({ text: 'Profile saved. Your dashboard is ready.', kind: 'success' }); }} />;

  const waterGoal = profile?.dailyWaterTargetMl || 2000;
  const caloriesGoal = profile?.dailyCalorieTarget || 0;
  const waterPercent = Math.min(100, Math.round(((dashboard?.waterConsumedMl || 0) / waterGoal) * 100));
  const caloriePercent = caloriesGoal ? Math.min(100, Math.round(((dashboard?.caloriesConsumed || 0) / caloriesGoal) * 100)) : 0;
  const displayDate = new Date(`${selectedDate}T12:00:00`).toLocaleDateString(undefined, { weekday: 'long', month: 'long', day: 'numeric' });
  return <div className={`app-frame ${mobileNav ? 'nav-open' : ''}`}>
    <aside className="sidebar">
      <a className="brand" href="#overview"><span className="brand-mark"><Icon name="nutrition" size={21} /></span><span>myroutine</span></a>
      <div className="workspace-label">YOUR SPACE</div>
      <nav aria-label="Main navigation" className="main-nav">{[
        ['Overview', 'home'], ['Daily routine', 'routine'], ['Nutrition', 'nutrition'], ['Workouts', 'workout'],
        ['Weight', 'weight'], ['Hydration', 'water'], ['Habits', 'habits'], ['Reminders', 'calendar'], ['Analytics', 'analytics'], ['Calendar', 'calendar'], ['Notifications', 'routine'], ['Settings', 'settings'],
      ].map(([label, icon]) => <button key={label} className={`nav-item ${activePage === label ? 'active' : ''}`} onClick={() => { setActivePage(label); setMobileNav(false); }}><Icon name={icon} /><span>{label}</span>{activePage === label && <i />}</button>)}</nav>
      <div className="sidebar-bottom"><div className="profile-chip"><div className="avatar">{user.firstName[0]}{user.lastName[0]}</div><span><strong>{user.firstName} {user.lastName}</strong><small>Personal space</small></span><button title="Sign out" aria-label="Sign out" onClick={signOut}><Icon name="logout" size={17} /></button></div></div>
    </aside>
    {mobileNav && <button className="scrim" aria-label="Close navigation" onClick={() => setMobileNav(false)} />}
    <main className="main-content">
      <header className="topbar"><button className="menu-toggle" aria-label="Open navigation" onClick={() => setMobileNav(true)}>☰</button><div className="breadcrumbs">MyRoutine <span>/</span> <strong>{activePage}</strong></div><div className="top-actions"><button className="theme-button" onClick={() => setDark(!dark)} aria-label={`Switch to ${dark ? 'light' : 'dark'} theme`}><Icon name={dark ? 'sun' : 'moon'} /></button><button className="quick-button" onClick={() => setQuickOpen(true)}><Icon name="plus" size={17} /><span>Quick add</span></button></div></header>
      <div className="page-wrap">
      {['Analytics','Calendar','Notifications'].includes(activePage) ? <ProductivityPage page={activePage as 'Analytics' | 'Calendar' | 'Notifications'} credentials={credentials} /> : activePage === 'Workouts' ? <><LiveWorkoutPage credentials={credentials}/><TrackerPage page="Workouts" credentials={credentials} user={user} date={selectedDate} profile={profile} onSaved={() => { void refresh(credentials); }} onDateChange={setSelectedDate} onSignOut={signOut}/></> : activePage !== 'Overview' ? <TrackerPage page={activePage as 'Weight' | 'Hydration' | 'Habits' | 'Nutrition' | 'Workouts' | 'Daily routine' | 'Reminders' | 'Settings'} credentials={credentials} user={user} date={selectedDate} profile={profile} onSaved={() => { void refresh(credentials); }} onDateChange={setSelectedDate} onSignOut={signOut} /> : <>
        <section className="page-heading"><div><p className="eyebrow">{displayDate}</p><h1>{greeting}, {user.firstName}<span className="heading-period">.</span></h1><p className="muted">A little check-in with yourself, whenever you're ready.</p></div><div className="date-picker"><button aria-label="Previous day" onClick={() => setSelectedDate(shiftDate(selectedDate, -1))}>‹</button><input aria-label="Select dashboard date" type="date" value={selectedDate} max={dateToday()} onChange={(e) => setSelectedDate(e.target.value)} /><button aria-label="Next day" disabled={selectedDate >= dateToday()} onClick={() => setSelectedDate(shiftDate(selectedDate, 1))}>›</button></div></section>
        {notice && <div className={`notice page-notice ${notice.kind}`} role="status"><span>{notice.text}</span><button aria-label="Dismiss message" onClick={() => setNotice(null)}>×</button></div>}
        {loading && !dashboard ? <div className="skeleton-grid" aria-label="Loading your day"><div className="skeleton large" /><div className="skeleton" /><div className="skeleton" /></div> : <>
          <section className="focus-grid" aria-label="Daily focus">
            <article className="card hydration-card"><div className="card-top"><div><span className="card-kicker">HYDRATION</span><h2>Water, one sip at a time</h2></div><span className="icon-bubble blue"><Icon name="water" /></span></div><div className="water-content"><div className="water-ring" style={{ '--progress': `${waterPercent}%` } as CSSProperties}><div><strong>{waterPercent}<small>%</small></strong><span>of daily goal</span></div></div><div className="water-stats"><strong>{formatAmount(dashboard?.waterConsumedMl || 0)} <small>ml</small></strong><span>of {formatAmount(waterGoal)} ml</span><p>{formatAmount(Math.max(0, dashboard?.waterRemainingMl ?? waterGoal - (dashboard?.waterConsumedMl || 0)))} ml to go</p><button className="text-action" onClick={() => { setQuickType('water'); setAmount('250'); setQuickOpen(true); }}><Icon name="plus" size={15} /> Log water</button></div></div></article>
            <article className="card nutrition-card"><div className="card-top"><div><span className="card-kicker">NOURISHMENT</span><h2>Your fuel today</h2></div><span className="icon-bubble coral"><Icon name="nutrition" /></span></div><div className="nutrition-total"><strong>{Math.round(dashboard?.caloriesConsumed || 0).toLocaleString()}</strong><span> {caloriesGoal ? `of ${caloriesGoal.toLocaleString()} kcal` : 'kcal logged'}</span></div><div className="progress-track"><div className="progress-fill coral-fill" style={{ width: `${caloriePercent}%` }} /></div><div className="card-foot"><span>{caloriesGoal ? `${Math.round(dashboard?.caloriesRemaining || 0).toLocaleString()} kcal remaining` : 'Set a calorie goal in your profile'}</span><span>{caloriesGoal ? `${caloriePercent}%` : '—'}</span></div><div className="protein-row"><span>Protein</span><strong>{Math.round(dashboard?.proteinConsumedGrams || 0)} <small>g</small></strong><span className="protein-remain">{dashboard?.proteinRemainingGrams != null ? `${Math.round(dashboard.proteinRemainingGrams)} g left` : 'No goal set'}</span></div></article>
          </section>
          <section className="lower-grid"><article className="card day-card"><div className="section-title"><div><span className="card-kicker">YOUR DAY</span><h2>Daily rhythm</h2></div><span className="soft-pill">{dashboard?.date === dateToday() ? 'Today' : 'Past day'}</span></div><div className="rhythm-grid"><div className="rhythm-item"><span className="rhythm-icon peach">☀</span><div><small>Woke up</small><strong>{dashboard?.wakeUpTime || 'Not logged'}</strong></div></div><div className="rhythm-item"><span className="rhythm-icon lilac">◷</span><div><small>Sleep</small><strong>{dashboard?.sleepDurationMinutes ? `${Math.floor(dashboard.sleepDurationMinutes / 60)}h ${dashboard.sleepDurationMinutes % 60}m` : 'Not logged'}</strong></div></div><div className="rhythm-item"><span className="rhythm-icon green">↗</span><div><small>Productive time</small><strong>{dashboard?.productivityHours ? `${dashboard.productivityHours.toFixed(1)} hrs` : '0 hrs'}</strong></div></div><div className="rhythm-item"><span className="rhythm-icon blue">⌁</span><div><small>Movement</small><strong>{dashboard?.workoutCount ? `${dashboard.workoutCount} session${dashboard.workoutCount > 1 ? 's' : ''}` : 'Rest or move'}</strong></div></div></div><div className="weight-strip"><div><span className="tiny-dot" />Morning weight</div><strong>{dashboard?.currentWeightKg ? `${dashboard.currentWeightKg} kg` : 'Not logged'}</strong><button aria-label="Log weight" onClick={() => { setQuickType('weight'); setAmount(''); setQuickOpen(true); }}><Icon name="plus" size={16} /></button></div></article>
            <article className="card habits-card"><div className="section-title"><div><span className="card-kicker">SMALL PROMISES</span><h2>Habits</h2></div><span className="habit-count">{dashboard?.completedHabits?.length || 0}<i>/</i>{(dashboard?.completedHabits?.length || 0) + (dashboard?.pendingHabits?.length || 0)}</span></div><div className="habit-list">{(dashboard?.completedHabits || []).map((habit) => <div className="habit-line done" key={habit}><span className="check-mark">✓</span><span>{habit}</span></div>)}{(dashboard?.pendingHabits || []).map((habit) => <div className="habit-line" key={habit}><span className="check-empty" /><span>{habit}</span></div>)}{!dashboard?.completedHabits?.length && !dashboard?.pendingHabits?.length && <div className="empty-inline"><span className="empty-spark">✳</span><div><strong>Your habits will show up here</strong><small>Start with one small thing that matters to you.</small></div></div>}</div></article></section>
          <section className="bottom-grid"><article className="card notes-card"><div className="section-title"><div><span className="card-kicker">A MOMENT TO NOTICE</span><h2>Daily note</h2></div><span className="note-mark">“</span></div><p>{dashboard?.dailyNotes || 'A quiet space for a thought, a win, or anything you want to remember about today.'}</p></article><article className="card reminder-card"><div className="section-title"><div><span className="card-kicker">UP NEXT</span><h2>Reminders</h2></div><span className="icon-bubble lavender"><Icon name="routine" /></span></div>{dashboard?.upcomingReminders?.length ? dashboard.upcomingReminders.slice(0, 3).map((reminder) => <div className="reminder-line" key={reminder.id}><span className="reminder-dot" /><span>{reminder.title}</span><small>{reminder.scheduledAt ? new Date(reminder.scheduledAt).toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' }) : 'Today'}</small></div>) : <div className="empty-reminder">Nothing scheduled for now. Keep your day open.</div>}</article></section>
        </>}
        </>}
        <footer className="page-footer"><span>MyRoutine</span><span>Go gently. Keep going.</span></footer>
      </div>
      <nav className="mobile-tabs" aria-label="Quick navigation">{[['Overview', 'home'], ['Hydration', 'water'], ['Nutrition', 'nutrition'], ['Workouts', 'workout'], ['Habits', 'habits']].map(([label, icon]) => <button key={label} className={activePage === label ? 'selected' : ''} onClick={() => setActivePage(label)}><Icon name={icon} size={18} /><span>{label === 'Overview' ? 'Home' : label}</span></button>)}</nav>
    </main>
    {quickOpen && <div className="modal-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget) setQuickOpen(false); }}><section className="quick-modal" role="dialog" aria-modal="true" aria-labelledby="quick-title"><div className="modal-header"><div><span className="card-kicker">A QUICK CHECK-IN</span><h2 id="quick-title">Log {quickType === 'water' ? 'some water' : 'your weight'}</h2></div><button className="close-button" onClick={() => setQuickOpen(false)} aria-label="Close">×</button></div><form onSubmit={quickAdd}><label>{quickType === 'water' ? 'Amount' : `Weight (${profile?.preferredWeightUnit === 'LB' ? 'lb' : 'kg'})`}<div className="amount-input"><input autoFocus type="number" min="0.1" step="any" value={amount} onChange={(e) => setAmount(e.target.value)} required /><span>{quickType === 'water' ? 'ml' : profile?.preferredWeightUnit === 'LB' ? 'lb' : 'kg'}</span></div></label>{quickType === 'water' && <div className="quick-presets">{['100', '250', '500', '1000'].map((value) => <button type="button" key={value} onClick={() => setAmount(value)}>{value === '1000' ? '1 L' : `${value} ml`}</button>)}</div>}<div className="modal-actions"><button type="button" className="secondary-button" onClick={() => setQuickOpen(false)}>Cancel</button><button className="primary-button" type="submit">Save entry</button></div></form></section></div>}
  </div>;
}

function shiftDate(date: string, days: number) { const d = new Date(`${date}T12:00:00`); d.setDate(d.getDate() + days); return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`; }
function zonedNoonIso(date: string, timeZone?: string) {
  const zone = timeZone || Intl.DateTimeFormat().resolvedOptions().timeZone;
  const target = new Date(`${date}T12:00:00Z`);
  const parts = new Intl.DateTimeFormat('en-CA', { timeZone: zone, year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', hourCycle: 'h23' }).formatToParts(target);
  const values = Object.fromEntries(parts.map(({ type, value }) => [type, value]));
  const shownAsUtc = Date.UTC(Number(values.year), Number(values.month) - 1, Number(values.day), Number(values.hour), Number(values.minute));
  return new Date(target.getTime() - (shownAsUtc - target.getTime())).toISOString();
}
function formatAmount(amount: number) { return Math.round(amount).toLocaleString(); }

export default App;
