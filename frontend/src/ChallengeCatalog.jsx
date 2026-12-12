import React from "react";
import { categories, difficulties } from "./catalog.js";

function Filter({ label, options, value, change, busy }) {
  return (
    <select
      aria-label={label}
      disabled={busy}
      value={value}
      onChange={(e) => change(e.target.value)}
    >
      <option value="">전체 {label}</option>
      {Object.entries(options).map(([key, title]) => (
        <option key={key} value={key}>
          {title}
        </option>
      ))}
    </select>
  );
}

export default function ChallengeCatalog({
  items,
  filters,
  change,
  busy,
  id,
  select,
  passed,
}) {
  return (
    <nav aria-label="문제 목록">
      <div className="filters">
        <Filter
          label="유형"
          options={categories}
          value={filters.category}
          busy={busy}
          change={(category) => change({ ...filters, category })}
        />
        <Filter
          label="난이도"
          options={difficulties}
          value={filters.difficulty}
          busy={busy}
          change={(difficulty) => change({ ...filters, difficulty })}
        />
      </div>
      <div className="choices">
        {items.map((c) => (
          <button
            key={c.id}
            disabled={busy}
            aria-current={id === c.id}
            onClick={() => select(c.id)}
          >
            <small>
              {passed[c.id] && "✓ "}
              {difficulties[c.difficulty]} · {c.minutes}분
            </small>
            <b>{c.pattern}</b>
          </button>
        ))}
      </div>
    </nav>
  );
}
