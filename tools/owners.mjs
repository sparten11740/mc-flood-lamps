/** Read one /luminel owners reply. Owners with expired leases may still have a row. */
export function floodLampCounts(rows) {
  for (const { text } of rows) {
    const match = /\bfloodlamps:\s*(\d+) placed,\s*(\d+) drawn\b/i.exec(text);
    if (match) return [Number(match[1]), Number(match[2])];
  }
  if (rows.some(({ text }) => /\bNo owner has lights placed\b/i.test(text))) return [0, 0];
  return null;
}
