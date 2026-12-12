import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import Editor, { loader } from '@monaco-editor/react';
import * as monaco from 'monaco-editor';
import EditorWorker from 'monaco-editor/esm/vs/editor/editor.worker?worker';
import './style.css';
self.MonacoEnvironment = { getWorker: () => new EditorWorker() };
loader.config({ monaco });
async function api(path, options) {
  const response = await fetch('/api/challenges' + path, options);
  if (!response.ok) throw new Error(`API error (${response.status})`);
  return response.json();
}
function load(key, fallback) { try { return localStorage.getItem(key) ?? fallback; } catch { return fallback; } }
function save(key, value) { try { localStorage.setItem(key, value); } catch {} }
function App() {
  const [list, setList] = useState([]), [id, setId] = useState(''), [exercise, setExercise] = useState(null);
  const [source, setSource] = useState(''), [result, setResult] = useState(null), [solution, setSolution] = useState(null);
  const [busy, setBusy] = useState(false), [error, setError] = useState('');
  const [passed, setPassed] = useState(() => { try { return JSON.parse(load('gym:passed', '{}')) || {}; } catch { return {}; } });
  useEffect(() => { let active = true; api('').then(items => { if (active) { setList(items); setId(items[0]?.id ?? ''); }}).catch(e => active && setError(e.message)); return () => { active = false; }; }, []);
  useEffect(() => {
    if (!id) return;
    let active = true; setExercise(null); setResult(null); setSolution(null); setError('');
    api('/' + id).then(data => { if (active) { setExercise(data); setSource(load('gym:draft:' + id, data.starter)); } }).catch(e => active && setError(e.message));
    return () => { active = false; };
  }, [id]);
  function edit(value) { const next = value ?? ''; setSource(next); save('gym:draft:' + id, next); setResult(null); }
  async function run() {
    setBusy(true); setError(''); setResult(null);
    try {
      const data = await api('/' + id + '/run', { method:'POST', headers:{'Content-Type':'application/json'}, body:JSON.stringify({source}) });
      setResult(data);
      if (data.status === 'PASSED') { const next = {...passed, [id]:true}; setPassed(next); save('gym:passed', JSON.stringify(next)); }
    } catch(e) { setError(e.message); } finally { setBusy(false); }
  }
  async function reveal() { setBusy(true); setError(''); try { setSolution(await api('/' + id + '/solution')); } catch(e) { setError(e.message); } finally { setBusy(false); } }
  const ready = exercise?.challenge.id === id;
  return <><header><strong>Kotlin<span>Gym</span></strong><span className="muted">Design practice · {list.filter(c => passed[c.id]).length}/{list.length} completed</span></header>
    <main><nav><h2>Challenges</h2>{list.map(c => <button key={c.id} disabled={busy} className={id===c.id?'selected':''} onClick={()=>setId(c.id)}><small>{c.pattern} · {c.minutes} min</small><b>{passed[c.id]?'✓ ':''}{c.title}</b></button>)}</nav>
    <section className="problem">{error && <p role="alert" className="error">{error}</p>}{ready ? <><small>{exercise.challenge.pattern}</small><h1>{exercise.challenge.title}</h1><p>{exercise.challenge.description}</p><h3>Requirements</h3><ol>{exercise.challenge.requirements.map(r=><li key={r}>{r}</li>)}</ol><button disabled={busy} onClick={()=>solution?setSolution(null):reveal()}>{solution?'Hide solution':'Reveal solution'}</button>{solution && <><p>{solution.notes}</p><pre>{solution.source}</pre></>}</>:<p>Loading challenge…</p>}</section>
    <section className="workspace">{ready && <><div className="toolbar"><span>Submission.kt</span><div><button disabled={busy} onClick={()=>{if(confirm('Replace your saved draft with starter code?'))edit(exercise.starter);}}>Reset</button><button className="primary" disabled={busy} onClick={run}>{busy?'Working…':'Run tests'}</button></div></div><Editor height="min(58vh, 620px)" language="kotlin" theme="vs-dark" value={source} onChange={edit} options={{readOnly:busy,minimap:{enabled:false},fontSize:14,tabSize:4,automaticLayout:true}}/><div className="output"><b className={result?.status==='PASSED'?'success':result?'error':''}>{result?.status ?? 'Test output'}</b><pre>{result?.output ?? 'Run tests to compile and validate your implementation.'}</pre></div></>}</section></main></>;
}
createRoot(document.getElementById('root')).render(<App/>);
