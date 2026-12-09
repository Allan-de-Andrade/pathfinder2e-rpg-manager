const proficiencyValues = ['UNTRAINED', 'TRAINED', 'EXPERT', 'MASTER', 'LEGENDARY'] as const;
export type SkillProficiency = typeof proficiencyValues[number];

/** Normalizes the proficiency shapes returned by different API response versions. */
export function normalizeSkillProficiency(value: unknown): SkillProficiency | null {
  if (typeof value === 'string') {
    const normalized = value.trim().toUpperCase().split('.').pop() ?? '';
    const match = proficiencyValues.find(proficiency => proficiency === normalized);
    if (match) return match;
    const labelMatch: Record<string, SkillProficiency> = {
      'NÃO TREINADA': 'UNTRAINED',
      'NAO TREINADA': 'UNTRAINED',
      'NÃO TREINADO': 'UNTRAINED',
      'NAO TREINADO': 'UNTRAINED',
      UNTRAINED: 'UNTRAINED',
      TREINADA: 'TRAINED',
      TREINADO: 'TRAINED',
      TRAINED: 'TRAINED',
      ESPECIALISTA: 'EXPERT',
      EXPERT: 'EXPERT',
      MESTRE: 'MASTER',
      MASTER: 'MASTER',
      LENDÁRIA: 'LEGENDARY',
      LENDARIA: 'LEGENDARY',
      LEGENDARY: 'LEGENDARY',
    };
    return labelMatch[normalized] ?? null;
  }

  if (!value || typeof value !== 'object') return null;
  const record = value as Record<string, unknown>;
  for (const key of ['proficiency', 'proficiencyLevel', 'rank', 'training', 'trainingLevel', 'name', 'value']) {
    if (record[key] !== undefined && record[key] !== value) {
      const normalized = normalizeSkillProficiency(record[key]);
      if (normalized) return normalized;
    }
  }
  if (typeof record['trained'] === 'boolean') return record['trained'] ? 'TRAINED' : 'UNTRAINED';
  return null;
}
