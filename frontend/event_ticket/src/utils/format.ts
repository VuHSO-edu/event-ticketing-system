export function formatCurrency(amount: number, currency: string = 'USD'): string {
  try {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency,
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    }).format(amount);
  } catch {
    return `${currency} ${amount.toFixed(2)}`;
  }
}

const categoryIcons: Record<string, string> = {
  Music: 'music_note',
  Technology: 'terminal',
  Education: 'school',
  Gaming: 'sports_esports',
  Sports: 'sports_soccer',
  Business: 'business_center',
  Arts: 'palette',
  Food: 'restaurant',
  Health: 'health_and_safety',
  Other: 'category',
};

export function getCategoryIcon(category?: string): string {
  return categoryIcons[category || ''] || 'event';
}
