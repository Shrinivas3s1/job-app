import React, { useEffect, useRef, useState } from 'react'
import { createRoot } from 'react-dom/client'
import { ArrowRight, BriefcaseBusiness, LogOut, Pencil, Plus, Search, Trash2, X } from 'lucide-react'
import './style.css'

let token

async function request(path, method = 'GET', body) {
  const headers = method === 'GET' ? {} : { 'X-CSRF-TOKEN': token }
  if (body && !(body instanceof URLSearchParams)) {
    headers['Content-Type'] = 'application/json'
    body = JSON.stringify(body)
  }
  const response = await fetch('/api/' + path, { method, headers, body })
  if (response.status === 401 && path === 'login') throw Error('Check your username and password.')
  if ([401, 403].includes(response.status)) {
    location.reload()
    throw Error('Session expired.')
  }
  if (!response.ok) throw Error(response.status === 400 ? 'Check the job details and try again.' : 'Request failed. Refresh and try again.')
  if (response.headers.get('content-type')?.includes('application/json')) return response.json()
}

function Brand() {
  return <div className="brand"><span><BriefcaseBusiness size={20}/></span>Job App</div>
}

function Login({ refresh }) {
  const [error, setError] = useState('')
  async function login(event) {
    event.preventDefault()
    try {
      await request('login', 'POST', new URLSearchParams(new FormData(event.currentTarget)))
      await refresh()
    } catch (e) { setError(e.message) }
  }
  return <main className="login">
    <form onSubmit={login}>
      <Brand/>
      <h1>Sign in</h1>
      <p>Manage your job postings.</p>
      <label>Username<input name="username" autoComplete="username" defaultValue="admin" required/></label>
      <label>Password<input type="password" name="password" autoComplete="current-password" required/></label>
      <p role="alert">{error}</p>
      <button>Sign in <ArrowRight size={17}/></button>
    </form>
  </main>
}

function Editor({ job, removing, close, saved }) {
  const ref = useRef(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  useEffect(() => { ref.current.showModal() }, [])
  const action = removing ? 'Delete job' : job.postId ? 'Save changes' : 'Post job'
  async function submit(event) {
    event.preventDefault()
    const fields = Object.fromEntries(new FormData(event.currentTarget))
    setBusy(true)
    try {
      const path = job.postId ? 'jobs/' + job.postId : 'jobs'
      if (removing) await request(path, 'DELETE')
      else {
        const skills = fields.skills.split(',').map(x => x.trim()).filter(Boolean)
        if (!skills.length || skills.length > 12 || skills.some(x => x.length > 40))
          throw Error('Enter 1 to 12 skills, up to 40 characters each.')
        await request(path, job.postId ? 'PUT' : 'POST', {
          postProfile: fields.title, postDesc: fields.description,
          reqExperience: Number(fields.years), postTechStack: skills
        })
      }
      saved()
    } catch (e) { setError(e.message); setBusy(false) }
  }
  return <dialog ref={ref} onCancel={e => busy ? e.preventDefault() : close()} aria-labelledby="heading">
    <form onSubmit={submit}>
      <div className="row"><h2 id="heading">{removing ? 'Delete job?' : job.postId ? 'Edit job' : 'New job'}</h2>
        <button type="button" className="icon" disabled={busy} onClick={close} aria-label="Close"><X/></button>
      </div>
      {removing ? <p>This will permanently remove {job.postProfile}.</p> : <>
        <label>Job title<input name="title" defaultValue={job.postProfile} maxLength="90" required/></label>
        <label>Description<textarea name="description" defaultValue={job.postDesc} maxLength="2000" rows="4" required/></label>
        <label>Experience in years<input name="years" type="number" min="0" max="60" defaultValue={job.reqExperience ?? 0} required/></label>
        <label>Skills, separated by commas<input name="skills" placeholder="Java, SQL" defaultValue={job.postTechStack?.join(', ')} required/></label>
      </>}
      <p role="alert">{error}</p>
      <div className="actions">
        <button type="button" className="plain" disabled={busy} onClick={close}>Cancel</button>
        <button disabled={busy} className={removing ? 'danger' : ''}>{action}</button>
      </div>
    </form>
  </dialog>
}

function Board({ refresh, username }) {
  const [jobs, setJobs] = useState(null)
  const [query, setQuery] = useState('')
  const [editor, setEditor] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function load(examples = false) {
    setLoading(true)
    setError('')
    try {
      if (examples) await request('examples', 'POST')
      setJobs(await request('jobs'))
    } catch (e) { setError(e.message) }
    finally { setLoading(false) }
  }
  useEffect(() => { load() }, [])
  const matches = jobs?.filter(job => [job.postProfile, job.postDesc, ...job.postTechStack]
    .some(text => text.toLowerCase().includes(query.trim().toLowerCase())))
  async function logout() {
    try { await request('logout', 'POST'); await refresh() }
    catch (e) { setError(e.message) }
  }
  return <>
    <header><div className="wrap row"><Brand/><button className="plain" onClick={logout} title={username}><LogOut size={16}/>Sign out</button></div></header>
    <main className="wrap">
      <div className="row"><h1>Job postings</h1>
        <button onClick={() => setEditor({job: {}})}><Plus size={18}/>New job</button>
      </div>
      <div className="search"><Search size={19}/><input type="search" aria-label="Search jobs" placeholder="Search by title, description or skill" value={query} onChange={e => setQuery(e.target.value)}/></div>
      {error && <p role="alert">{error} <button className="plain" onClick={() => load()}>Retry</button></p>}
      {loading && <p role="status">Loading jobs...</p>}
      {!loading && matches?.length === 0 && <section>
        <BriefcaseBusiness size={30}/>
        <h2>{jobs.length ? 'No matching jobs' : 'No jobs yet'}</h2>
        <p>{jobs.length ? 'Try another title or skill.' : 'Post your first role or start with five examples.'}</p>
        <button className="plain" onClick={() => jobs.length ? setQuery('') : load(true)}>{jobs.length ? 'Clear search' : 'Load examples'}</button>
      </section>}
      {matches?.map(job => <article key={job.postId}>
        <div className="row">
          <h2>{job.postProfile}</h2>
          <div className="tools">
            <button className="icon" aria-label={'Edit ' + job.postProfile} title="Edit job" onClick={() => setEditor({job})}><Pencil size={17}/></button>
            <button className="icon remove" aria-label={'Delete ' + job.postProfile} title="Delete job" onClick={() => setEditor({job, removing:true})}><Trash2 size={17}/></button>
          </div>
        </div>
        <small>{job.reqExperience ? job.reqExperience + '+ years of experience' : 'Entry level'}</small>
        <p>{job.postDesc}</p>
        <div className="skills">{job.postTechStack.map(skill => <span key={skill}>{skill}</span>)}</div>
      </article>)}
    </main>
    {editor && <Editor {...editor} close={() => setEditor(null)} saved={() => { setEditor(null); setQuery(''); load() }}/>}
  </>
}

function App() {
  const [user, setUser] = useState(null)
  const [error, setError] = useState('')
  async function refresh() {
    const session = await request('session')
    token = session.csrf
    setUser(session.username)
  }
  useEffect(() => { refresh().catch(() => setError('Cannot reach Job App. Check the server and reload.')) }, [])
  if (user === null) return <main className="wrap">{error || 'Loading...'}</main>
  return user ? <Board refresh={refresh} username={user}/> : <Login refresh={refresh}/>
}

createRoot(document.getElementById('root')).render(<App/>)
