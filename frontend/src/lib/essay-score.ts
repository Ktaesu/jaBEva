/** Self-grading score: the sum of the weights of the checked rubric items. */
export function sumChecked(items: { weight: number }[], checked: boolean[]): number {
  return items.reduce((sum, item, i) => (checked[i] ? sum + item.weight : sum), 0);
}
