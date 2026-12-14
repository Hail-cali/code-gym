import { useEffect, useState } from "react";
import { filterChallenges, nextChallenge, progressKey } from "./catalog.js";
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
export function usePractice() {
  const [filters, setFilters] = useState({ category: "", difficulty: "" });
  const [list, setList] = useState([]),
    [id, setId] = useState(""),
    [exercise, setExercise] = useState(null);
  const [source, setSource] = useState(""),
    [result, setResult] = useState(null),
    [solution, setSolution] = useState(null);
  const [busy, setBusy] = useState(false),
    [error, setError] = useState("");
  const [history, setHistory] = useState(() => {
    try {
      return JSON.parse(load("gym:passed", "{}")) || {};
    } catch {
      return {};
    }
  });
  const passed = Object.fromEntries(
    list.map((item) => [item.id, history[progressKey(item)]]),
  );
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
    let active = true;
    setExercise(null);
    setResult(null);
    setSolution(null);
    setError("");
    if (!id) return;
    api("/" + id)
      .then((data) => {
        if (active) {
          setExercise(data);
          setSource(load("gym:draft:" + progressKey(data.challenge), data.starter));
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
    save("gym:draft:" + progressKey(exercise.challenge), next);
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
        const next = { ...history, [progressKey(exercise.challenge)]: true };
        setHistory(next);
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

  const items = filterChallenges(list, filters);
  function change(filters) {
    const visible = filterChallenges(list, filters);
    setFilters(filters);
    if (!visible.some((c) => c.id === id)) setId(visible[0]?.id ?? "");
  }
  return {
    list,
    exercise,
    source,
    result,
    solution,
    error,
    edit,
    run,
    reveal,
    next: nextChallenge(items, id, passed),
    catalog: { items, filters, change, busy, id, select: setId, passed },
  };
}
