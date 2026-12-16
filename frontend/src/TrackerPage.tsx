import { FormEvent, useCallback, useEffect, useState } from 'react';
import { apiRequest, type Credentials } from './lib/api';

type TrackerName = 'Weight' | 'Hydration' | 'Habits' | 'Nutrition' | 'Workouts' | 'Daily routine' | 'Reminders' | 'Settings';
type Account = { firstName: string; lastName: string; email: string };
type TrackerProps = { page: TrackerName; credentials: Credentials; user: Account; date: string; profile: Record<string, unknown> | null; onSaved: () => void; onDateChange: (date: string) => void; onSignOut: () => void };
type Item = Record<string, unknown>;
type Page<T> = { content: T[] };
type ExerciseDraft = { id: number; name: string; sets: { id: number; reps: string; weight: string }[] };

const dayNames = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];
const values = (item: Item, key: string) => item[key] == null ? '' : String(item[key]);
const toInputTime = (date: string) => `${date}T09:00`;
const offsetDateTime = (input: string) => {
  const date = new Date(input);
  return Number.isNaN(date.getTime()) ? new Date().toISOString() : date.toISOString();
};
function normalizeSessionTimes(start: string, end: string): [string, string] {
  const startDate = new Date(start);
  let endDate = new Date(end);
  if (Number.isNaN(startDate.getTime()) || Number.isNaN(endDate.getTime())) return [new Date().toISOString(), new Date(Date.now() + 60_000).toISOString()];
  if (endDate <= startDate) { endDate = new Date(endDate); endDate.setDate(endDate.getDate() + 1); }
  return [startDate.toISOString(), endDate.toISOString()];
}

export default function TrackerPage({ page, credentials, user, date, profile, onSaved, onDateChange, onSignOut }: TrackerProps) {
  const [items, setItems] = useState<Item[]>([]);
  const [activity, setActivity] = useState<Item | null>(null);
  const [summary, setSummary] = useState<Item | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [weekdays, setWeekdays] = useState<string[]>(dayNames);
  const [meal, setMeal] = useState('BREAKFAST');
  const [muscleGroups, setMuscleGroups] = useState(['FULL_BODY']);
  const [exerciseDrafts, setExerciseDrafts] = useState<ExerciseDraft[]>([{ id: 1, name: '', sets: [{ id: 1, reps: '10', weight: '0' }] }]);

  const load = useCallback(async () => {
    setLoading(true); setError('');
    try {
      if (page === 'Weight') {
        const start = shiftDate(date, -89);
        const [result, weightSummary] = await Promise.all([
          apiRequest<Page<Item>>(`/weight-entries?startDate=${start}&endDate=${date}&page=0&size=100`, credentials),
          apiRequest<Item>(`/weight-entries/summary?asOf=${date}`, credentials),
        ]);
        setItems(result.content || []); setSummary(weightSummary);
      } else if (page === 'Hydration') {
        const result = await apiRequest<{ entries: Item[] }>(`/water-entries/daily-summary?date=${date}`, credentials); setItems(result.entries || []);
      } else if (page === 'Habits') {
        const [habits, dashboard] = await Promise.all([apiRequest<Item[]>('/habits', credentials), apiRequest<Item>(`/dashboard?date=${date}`, credentials)]);
        const completed = new Set([...(dashboard.completedHabits as string[] || [])]);
        setItems(habits.map((habit) => ({ ...habit, doneToday: completed.has(String(habit.name)) })));
      } else if (page === 'Nutrition') {
        const result = await apiRequest<{ entries: Item[] }>(`/food-entries/daily-summary?date=${date}`, credentials); setItems(result.entries || []);
      } else if (page === 'Workouts') {
        const result = await apiRequest<Page<Item>>(`/workouts?startDate=${date}&endDate=${date}&page=0&size=100`, credentials); setItems(result.content || []);
      } else if (page === 'Daily routine') {
        try { setActivity(await apiRequest<Item>(`/daily-activities/${date}`, credentials)); }
        catch (failure) { if (failure instanceof Error && (failure.message.includes('404') || failure.message.toLowerCase().includes('not found'))) setActivity(null); else throw failure; }
      } else if (page === 'Reminders') setItems(await apiRequest<Item[]>('/reminders', credentials));
      else if (page === 'Settings') setActivity(await apiRequest<Item>('/profile', credentials));
    } catch (failure) { setError(failure instanceof Error ? failure.message : 'Could not load this section.'); }
    finally { setLoading(false); }
  }, [credentials, date, page]);

  useEffect(() => { void load(); }, [load]);

  async function save(event: FormEvent<HTMLFormElement>, payload: Item, endpoint: string, method = 'POST') {
    event.preventDefault(); setSaving(true); setError(''); setSuccess('');
    try {
      await apiRequest(endpoint, credentials, { method, body: JSON.stringify(payload) });
      setSuccess('Saved. Your data is up to date.'); await load(); onSaved();
    } catch (failure) { setError(failure instanceof Error ? failure.message : 'Could not save this entry.'); }
    finally { setSaving(false); }
  }

  async function remove(endpoint: string) {
    if (!window.confirm('Delete this entry? This cannot be undone.')) return;
    try { await apiRequest(endpoint, credentials, { method: 'DELETE' }); setSuccess('Entry deleted.'); await load(); onSaved(); }
    catch (failure) { setError(failure instanceof Error ? failure.message : 'Could not delete this entry.'); }
  }

  const pageMeta: Record<TrackerName, { intro: string; icon: string }> = {
    Weight: { intro: 'Keep a gentle record of your progress over time.', icon: 'weight' },
    Hydration: { intro: 'Small sips add up. Log water as you go.', icon: 'water' },
    Habits: { intro: 'Build consistency with small actions that matter to you.', icon: 'habits' },
    Nutrition: { intro: 'Log meals and keep an eye on your daily nutrition.', icon: 'nutrition' },
    Workouts: { intro: 'Record your training sessions and exercises.', icon: 'workout' },
    'Daily routine': { intro: 'Track your sleep, notes, and focused time.', icon: 'routine' },
    Reminders: { intro: 'Create gentle reminders for your routine.', icon: 'calendar' },
    Settings: { intro: 'Manage personal targets and your fitness profile.', icon: 'settings' },
  };
  const meta = pageMeta[page];

  return <div className="tracker-page">
    <header className="tracker-heading"><div><span className="eyebrow">{page === 'Settings' ? 'YOUR PROFILE' : new Date(`${date}T12:00:00`).toLocaleDateString(undefined, { weekday: 'long', month: 'long', day: 'numeric' })}</span><h1>{page}</h1><p className="muted">{meta.intro}</p></div><div className="tracker-heading-actions">{page !== 'Settings' && <input aria-label="Select date" type="date" value={date} max={dateToday()} onChange={(event) => onDateChange(event.target.value)} />}<span className="tracker-icon">{meta.icon === 'water' ? '◉' : meta.icon === 'weight' ? '↗' : meta.icon === 'workout' ? '⌁' : meta.icon === 'habits' ? '✓' : meta.icon === 'nutrition' ? '✳' : meta.icon === 'routine' ? '◷' : '◌'}</span></div></header>
    {error && <div className="notice error" role="alert">{error}<button onClick={() => setError('')} aria-label="Dismiss">×</button></div>}{success && <div className="notice success" role="status">{success}<button onClick={() => setSuccess('')} aria-label="Dismiss">×</button></div>}
    <div className="tracker-layout">
      <section className="tracker-form-card"><span className="card-kicker">{page === 'Settings' ? 'PERSONALIZE MYROUTINE' : 'QUICK ENTRY'}</span><h2>{formTitle(page)}</h2>
        {page === 'Weight' && <form onSubmit={(e) => { const d = new FormData(e.currentTarget); void save(e, { date, weight: Number(d.get('weight')), unit: profile?.preferredWeightUnit || 'KG' }, '/weight-entries'); }}><label>Weight ({profile?.preferredWeightUnit === 'LB' ? 'lb' : 'kg'})<input name="weight" type="number" min="1" step="any" required autoFocus /></label><button className="primary-button" disabled={saving}>Save weight</button></form>}
        {page === 'Hydration' && <form onSubmit={(e) => { const d = new FormData(e.currentTarget); void save(e, { amount: Number(d.get('amount')), unit: d.get('unit'), consumedAt: offsetDateTime(toInputTime(date)) }, '/water-entries'); }}><label>Amount<input name="amount" type="number" min="1" step="any" defaultValue="250" required /></label><label>Unit<select name="unit"><option value="ML">Milliliters</option><option value="LITER">Liters</option><option value="FL_OZ">Fluid ounces</option></select></label><div className="preset-row">{[100, 250, 500, 1000].map((value) => <button type="button" key={value} onClick={(e) => { const form = e.currentTarget.form; const input = form?.elements.namedItem('amount') as HTMLInputElement | null; const unit = form?.elements.namedItem('unit') as HTMLSelectElement | null; if (input) input.value = String(value); if (unit) unit.value = 'ML'; }}>{value >= 1000 ? '1 L' : `${value} ml`}</button>)}</div><button className="primary-button" disabled={saving}>Log water</button></form>}
        {page === 'Habits' && <form onSubmit={(e) => { const d = new FormData(e.currentTarget); void save(e, { name: d.get('name'), description: d.get('description') || '', dailySchedule: d.get('schedule') === 'daily', scheduledDays: d.get('schedule') === 'daily' ? [] : weekdays, active: true }, '/habits'); }}><label>Habit name<input name="name" maxLength={100} placeholder="e.g. Read for 10 minutes" required /></label><label>Note (optional)<input name="description" maxLength={1000} /></label><label>Schedule<select name="schedule"><option value="daily">Every day</option><option value="selected">Selected days</option></select></label><div className="day-picker">{dayNames.map((day) => <button className={weekdays.includes(day) ? 'chosen' : ''} type="button" key={day} onClick={() => setWeekdays((current) => current.includes(day) ? current.filter((item) => item !== day) : [...current, day])}>{day.slice(0, 1)}</button>)}</div><button className="primary-button" disabled={saving}>Create habit</button></form>}
        {page === 'Nutrition' && <form onSubmit={(e) => { const d = new FormData(e.currentTarget); void save(e, { foodName: d.get('foodName'), quantity: Number(d.get('quantity')), quantityUnit: d.get('unit'), calories: Number(d.get('calories')), proteinGrams: Number(d.get('protein') || 0), carbohydratesGrams: Number(d.get('carbs') || 0), fatGrams: Number(d.get('fat') || 0), mealType: meal, consumedAt: offsetDateTime(toInputTime(date)) }, '/food-entries'); }}><label>Food name<input name="foodName" maxLength={120} required /></label><label>Meal<select value={meal} onChange={(e) => setMeal(e.target.value)}><option value="BREAKFAST">Breakfast</option><option value="LUNCH">Lunch</option><option value="DINNER">Dinner</option><option value="SNACK">Snack</option><option value="OTHER">Other</option></select></label><div className="field-pair"><label>Amount<input name="quantity" type="number" min="0.1" step="any" defaultValue="1" required /></label><label>Unit<input name="unit" defaultValue="serving" maxLength={32} required /></label></div><label>Calories<input name="calories" type="number" min="0" step="any" required /></label><div className="field-pair"><label>Protein (g)<input name="protein" type="number" min="0" step="any" defaultValue="0" /></label><label>Carbs (g)<input name="carbs" type="number" min="0" step="any" defaultValue="0" /></label><label>Fat (g)<input name="fat" type="number" min="0" step="any" defaultValue="0" /></label></div><button className="primary-button" disabled={saving}>Log food</button></form>}
        {page === 'Workouts' && <form onSubmit={(e) => { const d = new FormData(e.currentTarget); const endedAt = new Date(); const startedAt = new Date(endedAt.getTime() - Number(d.get('duration')) * 60_000); void save(e, { workoutDate: date, startedAt: startedAt.toISOString(), endedAt: endedAt.toISOString(), notes: d.get('notes') || '', muscleGroups, exercises: exerciseDrafts.map((exercise) => ({ exerciseName: exercise.name, notes: '', sets: exercise.sets.map((set) => ({ repetitions: Number(set.reps), weightKg: Number(set.weight || 0), restDurationSeconds: 90 })) })) }, '/workouts'); }}><label>Muscle groups</label><div className="muscle-picker">{['FULL_BODY', 'UPPER_BODY', 'LOWER_BODY', 'CHEST', 'BACK', 'BICEPS', 'TRICEPS', 'SHOULDERS', 'LEGS', 'ABS', 'CARDIO'].map((group) => <button type="button" className={muscleGroups.includes(group) ? 'chosen' : ''} key={group} onClick={() => setMuscleGroups((current) => current.includes(group) ? current.filter((item) => item !== group) : [...current.filter((item) => item !== 'FULL_BODY'), group])}>{group.replace('_', ' ').toLowerCase()}</button>)}</div><div className="workout-exercises">{exerciseDrafts.map((exercise, exerciseIndex) => <section className="exercise-draft" key={exercise.id}><div className="exercise-draft-title"><strong>Exercise {exerciseIndex + 1}</strong>{exerciseDrafts.length > 1 && <button type="button" onClick={() => setExerciseDrafts((current) => current.filter((item) => item.id !== exercise.id))}>Remove</button>}</div><label>Exercise name<input maxLength={120} placeholder="e.g. Goblet squat" value={exercise.name} onChange={(event) => setExerciseDrafts((current) => current.map((item) => item.id === exercise.id ? { ...item, name: event.target.value } : item))} required /></label>{exercise.sets.map((set, setIndex) => <div className="field-pair set-draft" key={set.id}><span>Set {setIndex + 1}</span><label>Weight kg<input type="number" min="0" step="any" value={set.weight} onChange={(event) => setExerciseDrafts((current) => current.map((item) => item.id === exercise.id ? { ...item, sets: item.sets.map((currentSet) => currentSet.id === set.id ? { ...currentSet, weight: event.target.value } : currentSet) } : item))} /></label><label>Reps<input type="number" min="1" value={set.reps} onChange={(event) => setExerciseDrafts((current) => current.map((item) => item.id === exercise.id ? { ...item, sets: item.sets.map((currentSet) => currentSet.id === set.id ? { ...currentSet, reps: event.target.value } : currentSet) } : item))} required /></label><button type="button" className="remove-set" aria-label={`Remove set ${setIndex + 1}`} onClick={() => setExerciseDrafts((current) => current.map((item) => item.id === exercise.id ? { ...item, sets: item.sets.filter((currentSet) => currentSet.id !== set.id) } : item))}>×</button></div>)}<button className="add-set-button" type="button" onClick={() => setExerciseDrafts((current) => current.map((item) => item.id === exercise.id ? { ...item, sets: [...item.sets, { id: Date.now(), reps: '10', weight: '0' }] } : item))}>+ Add set</button></section>)}</div><button className="secondary-button" type="button" onClick={() => setExerciseDrafts((current) => [...current, { id: Date.now(), name: '', sets: [{ id: Date.now() + 1, reps: '10', weight: '0' }] }])}>+ Add exercise</button><div className="field-pair"><label>Duration (minutes)<input name="duration" type="number" min="1" defaultValue="30" required /></label><label>Session note<input name="notes" maxLength={1000} /></label></div><button className="primary-button" disabled={saving || exerciseDrafts.some((exercise) => exercise.sets.length === 0)}>Save workout</button></form>}
        {page === 'Daily routine' && <><form onSubmit={(e) => { const d = new FormData(e.currentTarget); void save(e, { wakeUpTime: d.get('wake') || null, bedtime: d.get('bed') || null, notes: d.get('notes') || '' }, `/daily-activities/${date}`, 'PUT'); }}><div className="field-pair"><label>Wake up<input type="time" name="wake" defaultValue={values(activity || {}, 'wakeUpTime')} /></label><label>Bedtime<input type="time" name="bed" defaultValue={values(activity || {}, 'bedtime')} /></label></div><label>Daily note<textarea name="notes" rows={3} maxLength={4000} defaultValue={values(activity || {}, 'notes')} /></label><button className="primary-button" disabled={saving}>Save routine</button></form><form className="sub-form" onSubmit={(e) => { const d = new FormData(e.currentTarget); const [startedAt, endedAt] = normalizeSessionTimes(String(d.get('start')), String(d.get('end'))); void save(e, { startedAt, endedAt, description: d.get('description') }, `/daily-activities/${date}/productivity-sessions`); }}><h3>Log focused time</h3><label>What did you work on?<input name="description" maxLength={300} /></label><div className="field-pair"><label>Start<input type="datetime-local" name="start" defaultValue={toInputTime(date)} required /></label><label>End<input type="datetime-local" name="end" defaultValue={`${date}T10:00`} required /></label></div><button className="secondary-button" disabled={saving}>Add session</button></form></>}
        {page === 'Reminders' && <form onSubmit={(e) => { const d = new FormData(e.currentTarget); const recurrence = String(d.get('recurrence')); void save(e, { title: d.get('title'), message: d.get('message') || '', type: d.get('type'), recurrence, localTime: d.get('localTime'), oneTimeDate: recurrence === 'ONCE' ? date : null, weekdays: recurrence === 'WEEKLY' ? weekdays : [], enabled: true }, '/reminders'); }}><label>Reminder title<input name="title" maxLength={100} required /></label><label>Category<select name="type">{['WATER', 'MEAL', 'WORKOUT', 'MORNING_WEIGHT', 'HABIT', 'CUSTOM'].map((type) => <option key={type} value={type}>{type.replace('_', ' ').toLowerCase()}</option>)}</select></label><div className="field-pair"><label>Repeat<select name="recurrence"><option value="DAILY">Daily</option><option value="WEEKLY">Weekly</option><option value="ONCE">Once</option></select></label><label>Time<input name="localTime" type="time" defaultValue="09:00" required /></label></div><div className="day-picker">{dayNames.map((day) => <button className={weekdays.includes(day) ? 'chosen' : ''} type="button" key={day} onClick={() => setWeekdays((current) => current.includes(day) ? current.filter((item) => item !== day) : [...current, day])}>{day.slice(0, 1)}</button>)}</div><label>Message (optional)<input name="message" maxLength={1000} /></label><button className="primary-button" disabled={saving}>Create reminder</button></form>}
        {page === 'Settings' && <form onSubmit={(e) => { const d = new FormData(e.currentTarget); const optionalNumber = (name: string) => d.get(name) ? Number(d.get(name)) : null; void save(e, { dateOfBirth: d.get('dateOfBirth') || null, gender: d.get('gender') || null, heightCm: optionalNumber('heightCm'), startingWeightKg: optionalNumber('startingWeightKg'), targetWeightKg: optionalNumber('targetWeightKg'), activityLevel: d.get('activityLevel') || null, fitnessGoal: d.get('fitnessGoal') || null, dailyCalorieTarget: optionalNumber('dailyCalorieTarget'), dailyProteinTargetGrams: optionalNumber('dailyProteinTargetGrams'), dailyWaterTargetMl: optionalNumber('dailyWaterTargetMl'), preferredWeightUnit: d.get('preferredWeightUnit'), timeZone: d.get('timeZone') }, '/profile', 'PUT'); }}><div className="field-pair"><label>Height (cm)<input type="number" step="any" name="heightCm" defaultValue={values(profile || {}, 'heightCm')} /></label><label>Current weight (kg)<input type="number" step="any" name="startingWeightKg" defaultValue={values(profile || {}, 'startingWeightKg')} /></label><label>Target weight (kg)<input type="number" step="any" name="targetWeightKg" defaultValue={values(profile || {}, 'targetWeightKg')} /></label><label>Weight unit<select name="preferredWeightUnit" defaultValue={values(profile || {}, 'preferredWeightUnit') || 'KG'}><option value="KG">kg</option><option value="LB">lb</option></select></label><label>Fitness goal<select name="fitnessGoal" defaultValue={values(profile || {}, 'fitnessGoal')}><option value="">Choose</option>{['LOSE_WEIGHT', 'MAINTAIN_WEIGHT', 'GAIN_WEIGHT', 'BUILD_MUSCLE', 'IMPROVE_FITNESS'].map((value) => <option key={value}>{value}</option>)}</select></label><label>Activity level<select name="activityLevel" defaultValue={values(profile || {}, 'activityLevel')}><option value="">Choose</option>{['SEDENTARY', 'LIGHT', 'MODERATE', 'ACTIVE', 'VERY_ACTIVE'].map((value) => <option key={value}>{value}</option>)}</select></label><label>Calories / day<input type="number" name="dailyCalorieTarget" defaultValue={values(profile || {}, 'dailyCalorieTarget')} /></label><label>Protein (g) / day<input type="number" step="any" name="dailyProteinTargetGrams" defaultValue={values(profile || {}, 'dailyProteinTargetGrams')} /></label><label>Water (ml) / day<input type="number" step="any" name="dailyWaterTargetMl" defaultValue={values(profile || {}, 'dailyWaterTargetMl')} /></label><label>Time zone<input name="timeZone" defaultValue={values(profile || {}, 'timeZone') || Intl.DateTimeFormat().resolvedOptions().timeZone} /></label></div><button className="primary-button" disabled={saving}>Save profile</button></form>}
        {page === 'Settings' && <AccountSettings user={user} credentials={credentials} onSignOut={onSignOut} onSaved={onSaved} />}
      </section>
      <section className="tracker-list-card"><div className="section-title"><div><span className="card-kicker">SAVED IN YOUR ACCOUNT</span><h2>{listTitle(page)}</h2></div><span className="soft-pill">{page === 'Settings' ? 'Private' : `${items.length} ${items.length === 1 ? 'entry' : 'entries'}`}</span></div>
        {page === 'Weight' && summary && <div className="weight-summary">{([['Current', summary.currentWeightKg, 'kg'], ['7-day avg', summary.weeklyAverageKg, 'kg'], ['30-day avg', summary.monthlyAverageKg, 'kg'], ['To goal', summary.remainingToTargetKg, 'kg']] as const).map(([label, value, unit]) => <div key={label}><small>{label}</small><strong>{value == null ? '—' : `${Number(value).toFixed(1)} ${unit}`}</strong></div>)}</div>}
        {loading ? <div className="loading-line">Loading your records…</div> : page === 'Daily routine' ? <RoutineSummary activity={activity} onDelete={(id) => void remove(`/daily-activities/productivity-sessions/${id}`)} /> : page === 'Settings' ? <ProfileSummary profile={profile} /> : items.length === 0 ? <div className="empty-state"><span>✳</span><strong>No entries for this date</strong><small>Your data will appear here when you add it.</small></div> : <div className="entry-list">{items.map((item, index) => <Entry key={String(item.id ?? index)} page={page} item={item} weightUnit={values(profile || {}, 'preferredWeightUnit')} onToggle={() => void toggleHabit(item, credentials, date, load, onSaved, setError)} onDelete={() => void remove(deletePath(page, item.id))} />)}</div>}
      </section>
    </div>
  </div>;
}

async function toggleHabit(item: Item, credentials: Credentials, date: string, reload: () => Promise<void>, onSaved: () => void, setError: (value: string) => void) {
  try { await apiRequest(`/habits/${item.id}/completions?date=${date}`, credentials, { method: item.doneToday ? 'DELETE' : 'POST' }); await reload(); onSaved(); }
  catch (failure) { setError(failure instanceof Error ? failure.message : 'Could not update habit.'); }
}

function Entry({ page, item, weightUnit, onToggle, onDelete }: { page: TrackerName; item: Item; weightUnit: string; onToggle: () => void; onDelete: () => void }) {
  const stamp = values(item, 'consumedAt');
  const when = stamp ? new Date(stamp).toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' }) : '';
  return <article className="entry-row"><div className="entry-copy"><strong>{entryTitle(page, item, weightUnit)}</strong><small>{entryDetail(page, item)}{when ? ` · ${when}` : ''}</small></div>{page === 'Habits' ? <button className={`habit-toggle ${item.doneToday ? 'checked' : ''}`} onClick={onToggle} aria-label={`${item.doneToday ? 'Uncheck' : 'Complete'} ${values(item, 'name')}`}>{item.doneToday ? '✓' : ''}</button> : <button className="delete-entry" onClick={onDelete} aria-label={`Delete ${entryTitle(page, item, weightUnit)}`}>×</button>}</article>;
}

function AccountSettings({ user, credentials, onSignOut, onSaved }: { user: Account; credentials: Credentials; onSignOut: () => void; onSaved: () => void }) {
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [working, setWorking] = useState(false);
  async function submit(event: FormEvent<HTMLFormElement>, path: string, payload: Item, signOutAfter = false) {
    event.preventDefault(); setWorking(true); setError(''); setMessage('');
    try { await apiRequest(path, credentials, { method: 'PUT', body: JSON.stringify(payload) }); if (signOutAfter) onSignOut(); else { setMessage('Account details saved.'); onSaved(); } }
    catch (failure) { setError(failure instanceof Error ? failure.message : 'Could not save account details.'); }
    finally { setWorking(false); }
  }
  return <div className="account-settings"><div className="sub-form"><h3>Account</h3>{message && <div className="notice success" role="status">{message}</div>}{error && <div className="notice error" role="alert">{error}</div>}<form onSubmit={(event) => { const data = new FormData(event.currentTarget); void submit(event, '/users/me', { firstName: data.get('firstName'), lastName: data.get('lastName') }); }}><div className="field-pair"><label>First name<input name="firstName" maxLength={50} defaultValue={user.firstName} required /></label><label>Last name<input name="lastName" maxLength={50} defaultValue={user.lastName} required /></label></div><button className="secondary-button" disabled={working}>Save name</button></form></div>
    <div className="sub-form"><h3>Email address</h3><form onSubmit={(event) => { const data = new FormData(event.currentTarget); void submit(event, '/users/me/email', { email: data.get('email'), currentPassword: data.get('currentPassword') }, true); }}><label>Email<input type="email" name="email" defaultValue={user.email} required /></label><label>Current password<input type="password" name="currentPassword" autoComplete="current-password" required /></label><button className="secondary-button" disabled={working}>Change email and sign out</button></form></div>
    <div className="sub-form"><h3>Change password</h3><form onSubmit={(event) => { event.preventDefault(); const data = new FormData(event.currentTarget); const next = String(data.get('newPassword')); if (new TextEncoder().encode(next).length < 12 || new TextEncoder().encode(next).length > 72) { setError('Password must be 12–72 UTF-8 bytes.'); return; } void submit(event, '/users/me/password', { currentPassword: data.get('currentPassword'), newPassword: next }, true); }}><label>Current password<input type="password" name="currentPassword" autoComplete="current-password" required /></label><label>New password<input type="password" name="newPassword" minLength={12} maxLength={72} autoComplete="new-password" required /></label><button className="secondary-button" disabled={working}>Change password and sign out</button></form></div>
    <div className="danger-zone"><h3>Delete account</h3><p>This permanently deletes your account and its tracking records.</p><button className="danger-button" onClick={async () => { if (!window.confirm('Delete your account and all saved tracking data? This cannot be undone.')) return; setWorking(true); try { await apiRequest('/users/me', credentials, { method: 'DELETE' }); onSignOut(); } catch (failure) { setError(failure instanceof Error ? failure.message : 'Could not delete your account.'); } finally { setWorking(false); } }} disabled={working}>Delete account</button></div>
  </div>;
}

function RoutineSummary({ activity, onDelete }: { activity: Item | null; onDelete: (id: unknown) => void }) {
  if (!activity) return <div className="empty-state"><span>◷</span><strong>No routine saved yet</strong><small>Save your wake time, bedtime, or a daily note.</small></div>;
  const sessions = activity.productivitySessions as Item[] || [];
  return <><div className="routine-facts"><p><span>Wake up</span><strong>{values(activity, 'wakeUpTime') || '—'}</strong></p><p><span>Bedtime</span><strong>{values(activity, 'bedtime') || '—'}</strong></p><p><span>Sleep</span><strong>{activity.sleepDurationMinutes ? `${Math.floor(Number(activity.sleepDurationMinutes) / 60)}h ${Number(activity.sleepDurationMinutes) % 60}m` : '—'}</strong></p><p><span>Focused</span><strong>{values(activity, 'productivityHours') || '0'} hrs</strong></p></div>{values(activity, 'notes') && <p className="routine-note">{values(activity, 'notes')}</p>}{sessions.map((session) => <article className="entry-row" key={String(session.id)}><div className="entry-copy"><strong>{values(session, 'description') || 'Focus session'}</strong><small>{Math.round(Number(session.durationSeconds || 0) / 60)} minutes</small></div><button className="delete-entry" onClick={() => onDelete(session.id)}>×</button></article>)}</>;
}

function ProfileSummary({ profile }: { profile: Record<string, unknown> | null }) {
  if (!profile) return <div className="empty-state"><span>✳</span><strong>Profile not loaded</strong><small>Refresh this page or sign in again.</small></div>;
  const rows = [
    ['Current weight', profile.startingWeightKg ? `${values(profile, 'startingWeightKg')} kg` : 'Not set'],
    ['Target weight', profile.targetWeightKg ? `${values(profile, 'targetWeightKg')} kg` : 'Not set'],
    ['Fitness goal', values(profile, 'fitnessGoal').toLowerCase().replace(/_/g, ' ') || 'Not set'],
    ['Daily calories', profile.dailyCalorieTarget ? `${values(profile, 'dailyCalorieTarget')} kcal` : 'Not set'],
    ['Daily protein', profile.dailyProteinTargetGrams ? `${values(profile, 'dailyProteinTargetGrams')} g` : 'Not set'],
    ['Daily water', profile.dailyWaterTargetMl ? `${values(profile, 'dailyWaterTargetMl')} ml` : 'Not set'],
    ['Time zone', values(profile, 'timeZone') || 'UTC'],
  ];
  return <div className="routine-facts">{rows.map(([label, value]) => <p key={label}><span>{label}</span><strong>{value}</strong></p>)}</div>;
}

function formTitle(page: TrackerName) { return ({ Weight: 'Log a measurement', Hydration: 'Add a drink', Habits: 'Create a habit', Nutrition: 'Log a meal', Workouts: 'Record a workout', 'Daily routine': 'Your routine', Reminders: 'New reminder', Settings: 'Fitness details' })[page]; }
function listTitle(page: TrackerName) { return ({ Weight: '90-day weight history', Hydration: 'Today’s water', Habits: 'Your habits', Nutrition: 'Today’s food', Workouts: 'Training log', 'Daily routine': 'Today at a glance', Reminders: 'Your reminders', Settings: 'Profile' })[page]; }
function entryTitle(page: TrackerName, item: Item, weightUnit = 'KG') { if (page === 'Weight') { const kg = Number(item.weightKg); return `${(weightUnit === 'LB' ? kg * 2.20462262 : kg).toFixed(1)} ${weightUnit === 'LB' ? 'lb' : 'kg'}`; } if (page === 'Hydration') return `${Math.round(Number(item.amountMl)).toLocaleString()} ml water`; if (page === 'Nutrition') return `${values(item, 'foodName')} · ${values(item, 'mealType').toLowerCase()}`; if (page === 'Workouts') return (item.exercises as Item[] || []).map((exercise) => values(exercise, 'exerciseName')).join(', ') || 'Workout'; if (page === 'Reminders') return values(item, 'title'); return values(item, 'name'); }
function entryDetail(page: TrackerName, item: Item) { if (page === 'Weight') return new Date(`${values(item, 'date')}T12:00:00`).toLocaleDateString(); if (page === 'Hydration') return new Date(values(item, 'consumedAt')).toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' }); if (page === 'Nutrition') return `${Math.round(Number(item.calories))} kcal · ${values(item, 'quantity')} ${values(item, 'quantityUnit')}`; if (page === 'Workouts') return `${values(item, 'workoutDate')} · ${(item.muscleGroups as string[] || []).join(', ').toLowerCase().replace(/_/g, ' ')}`; if (page === 'Reminders') return `${values(item, 'localTime')} · ${values(item, 'recurrence').toLowerCase()}`; return values(item, 'description'); }
function deletePath(page: TrackerName, id: unknown) { if (page === 'Weight') return `/weight-entries/${id}`; if (page === 'Hydration') return `/water-entries/${id}`; if (page === 'Nutrition') return `/food-entries/${id}`; if (page === 'Workouts') return `/workouts/${id}`; if (page === 'Habits') return `/habits/${id}`; return `/reminders/${id}`; }
function dateToday() { const now = new Date(); return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`; }
function shiftDate(date: string, days: number) { const value = new Date(`${date}T12:00:00`); value.setDate(value.getDate() + days); return `${value.getFullYear()}-${String(value.getMonth() + 1).padStart(2, '0')}-${String(value.getDate()).padStart(2, '0')}`; }
