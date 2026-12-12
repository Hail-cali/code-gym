import React from "react";
import { createRoot } from "react-dom/client";
import Workspace from "./Workspace";
import { usePractice } from "./usePractice";
import ChallengeCatalog from "./ChallengeCatalog.jsx";
import { categories, difficulties } from "./catalog.js";

function App() {
  const {
    list,
    exercise,
    source,
    result,
    solution,
    error,
    edit,
    run,
    reveal,
    next,
    catalog,
  } = usePractice();
  const { id, passed, select, busy } = catalog;
  const ready = exercise?.challenge.id === id;
  const count = list.filter((c) => passed[c.id]).length;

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
        <ChallengeCatalog {...catalog} />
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
            !error &&
            (list.length && !id ? (
              <>
                <p>조건에 맞는 문제가 없습니다.</p>
                <button
                  onClick={() =>
                    catalog.change({ category: "", difficulty: "" })
                  }
                >
                  필터 초기화
                </button>
              </>
            ) : (
              <p>문제를 불러오는 중…</p>
            ))
          )}
        </section>
        {ready && (
          <Workspace
            key={id}
            {...{ source, edit, busy, run, result }}
            next={next && (() => select(next.id))}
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
      <small>
        {categories[challenge.category]} · {difficulties[challenge.difficulty]}{" "}
        · {challenge.minutes}분
      </small>
      <h3>{pattern}</h3>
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
