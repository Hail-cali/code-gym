import React, { useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import Workspace from "./Workspace";
async function api(path, options) {
  const response = await fetch("/api/challenges" + path, options);
  if (!response.ok) throw new Error(`API error (${response.status})`);
  return response.json();
}
function load(key, fallback) {
  try {
    return localStorage.getItem(key) ?? fallback;
  } catch {
    return fallback;
  }
}
function save(key, value) {
  try {
    localStorage.setItem(key, value);
  } catch {}
}
function App() {
  const [list, setList] = useState([]),
    [id, setId] = useState(""),
    [exercise, setExercise] = useState(null);
  const [source, setSource] = useState(""),
    [result, setResult] = useState(null),
    [solution, setSolution] = useState(null);
  const [busy, setBusy] = useState(false),
    [error, setError] = useState("");
  const [passed, setPassed] = useState(() => {
    try {
      return JSON.parse(load("gym:passed", "{}")) || {};
    } catch {
      return {};
    }
  });
  useEffect(() => {
    let active = true;
    api("")
      .then((items) => {
        if (active) {
          setList(items);
          setId(items[0]?.id ?? "");
        }
      })
      .catch((e) => active && setError(e.message));
    return () => {
      active = false;
    };
  }, []);
  useEffect(() => {
    if (!id) return;
    let active = true;
    setExercise(null);
    setResult(null);
    setSolution(null);
    setError("");
    api("/" + id)
      .then((data) => {
        if (active) {
          setExercise(data);
          setSource(load("gym:draft:" + id, data.starter));
        }
      })
      .catch((e) => active && setError(e.message));
    return () => {
      active = false;
    };
  }, [id]);
  function edit(value) {
    const next = value ?? "";
    setSource(next);
    save("gym:draft:" + id, next);
    setResult(null);
  }
  async function run() {
    setBusy(true);
    setError("");
    setResult(null);
    try {
      const data = await api("/" + id + "/run", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ source }),
      });
      setResult(data);
      if (data.status === "PASSED") {
        const next = { ...passed, [id]: true };
        setPassed(next);
        save("gym:passed", JSON.stringify(next));
      }
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }
  async function reveal() {
    setBusy(true);
    setError("");
    try {
      setSolution(await api("/" + id + "/solution"));
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }
  const ready = exercise?.challenge.id === id;
  const count = list.filter((c) => passed[c.id]).length;
  const next = list.find((c) => !passed[c.id]);
  return (
    <>
      <header>
        <strong>
          <i />
          Kotlin<span>Gym</span>
        </strong>
        <div className="progress">
          <progress value={count} max={list.length || 1} />
          {count} / {list.length} 완료
        </div>
      </header>
      <main>
        <nav>
          <h2>디자인 패턴</h2>
          {list.map((c, i) => (
            <button
              key={c.id}
              disabled={busy}
              aria-current={id === c.id}
              onClick={() => setId(c.id)}
            >
              <small>
                {passed[c.id] ? "✓" : String(i + 1).padStart(2, "0")}　
                {c.minutes}분
              </small>
              <b>{c.pattern}</b>
            </button>
          ))}
        </nav>
        <section className="problem">
          {error && (
            <p role="alert" className="error">
              {error}
            </p>
          )}
          {ready ? (
            <Problem
              key={id}
              challenge={exercise.challenge}
              busy={busy}
              solution={solution}
              toggle={() => (solution ? setSolution(null) : reveal())}
            />
          ) : (
            !error && <p>문제를 불러오는 중…</p>
          )}
        </section>
        {ready && (
          <Workspace
            key={id}
            {...{ source, edit, busy, run, result }}
            next={next && (() => setId(next.id))}
            reset={() => {
              if (confirm("저장된 코드를 초기화할까요?"))
                edit(exercise.starter);
            }}
          />
        )}
      </main>
    </>
  );
}

function Problem({ challenge, busy, solution, toggle }) {
  const { pattern, title, description, requirements, hint } = challenge;
  return (
    <>
      <small>{pattern}</small>
      <h1>{title}</h1>
      <p>{description}</p>
      <h3>구현 조건</h3>
      <ol>
        {requirements.map((r) => (
          <li key={r}>{r}</li>
        ))}
      </ol>
      {hint && (
        <details>
          <summary>힌트 보기</summary>
          <p>{hint}</p>
        </details>
      )}
      <button disabled={busy} onClick={toggle}>
        {solution ? "풀이 닫기" : "참고 풀이와 비교"}
      </button>
      {solution && (
        <>
          <p>{solution.notes}</p>
          <pre>{solution.source}</pre>
        </>
      )}
    </>
  );
}
createRoot(document.getElementById("root")).render(<App />);
