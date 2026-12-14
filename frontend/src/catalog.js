export const categories = {
  PATTERN: "디자인 패턴",
  SYSTEM_DESIGN: "시스템 설계",
};
export const difficulties = {
  BEGINNER: "초급",
  INTERMEDIATE: "중급",
  ADVANCED: "고급",
};

export function filterChallenges(list, { category, difficulty }) {
  return list.filter(
    (c) =>
      (!category || c.category === category) &&
      (!difficulty || c.difficulty === difficulty),
  );
}

export function nextChallenge(list, id, passed) {
  const start = list.findIndex((c) => c.id === id);
  return [...list.slice(start + 1), ...list.slice(0, start)].find(
    (c) => !passed[c.id],
  );
}

export function progressKey({ id, revision = 1 }) {
  return revision === 1 ? id : `${id}:v${revision}`;
}
