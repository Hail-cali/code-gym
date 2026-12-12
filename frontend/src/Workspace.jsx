import React from "react";
import Editor, { loader } from "@monaco-editor/react";
import * as monaco from "monaco-editor";
import EditorWorker from "monaco-editor/esm/vs/editor/editor.worker?worker";
import "./style.css";
self.MonacoEnvironment = { getWorker: () => new EditorWorker() };

loader.config({ monaco });
const labels = {
  PASSED: "통과",
  FAILED: "다시 도전",
  ERROR: "실행 오류",
  TIMEOUT: "시간 초과",
};

export default function Workspace({
  source,
  edit,
  reset,
  busy,
  run,
  result,
  next,
}) {
  return (
    <section className="workspace">
      <div className="toolbar">
        <span>◆　Submission.kt</span>
        <div>
          <button disabled={busy} onClick={reset}>
            초기화
          </button>
          <button className="primary" disabled={busy} onClick={run}>
            {busy ? "실행 중…" : "▶　테스트 실행"}
          </button>
        </div>
      </div>
      <Editor
        height="min(52vh, 590px)"
        language="kotlin"
        theme="vs-dark"
        value={source}
        onChange={edit}
        options={{
          autoIndent: "keep",
          readOnly: busy,
          minimap: { enabled: false },
          fontSize: 14,
          padding: { top: 18 },
          tabSize: 4,
          automaticLayout: true,
          wordWrap: "on",
          scrollBeyondLastLine: false,
        }}
      />
      <div className="output" aria-live="polite">
        <b
          className={
            result?.status === "PASSED" ? "success" : result ? "error" : ""
          }
        >
          {busy
            ? "Kotlin 컴파일 및 테스트 중…"
            : (labels[result?.status] ?? "테스트 결과")}
        </b>
        {next && result?.status === "PASSED" && (
          <button onClick={next}>다음 문제 →</button>
        )}
        <pre>
          {result?.output ??
            (!busy && "TODO()를 구현한 뒤 테스트를 실행하세요.")}
        </pre>
      </div>
    </section>
  );
}
