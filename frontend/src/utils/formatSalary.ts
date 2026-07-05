/**
 * CareerHub — Salary Formatting Utility
 */

/**
 * Format salary range for display.
 * Examples:
 *   formatSalary(50000, 80000, 'INR') → "₹50K - ₹80K"
 *   formatSalary(null, null, 'INR') → "Not disclosed"
 *   formatSalary(30000, null, 'USD') → "$30K+"
 */
export function formatSalary(
  min: number | undefined | null,
  max: number | undefined | null,
  currency: string = 'INR'
): string {
  if (!min && !max) return 'Not disclosed';

  const symbol = getCurrencySymbol(currency);
  const formatNum = (n: number) => {
    if (n >= 100000) return `${(n / 100000).toFixed(n % 100000 === 0 ? 0 : 1)}L`;
    if (n >= 1000) return `${(n / 1000).toFixed(n % 1000 === 0 ? 0 : 1)}K`;
    return n.toString();
  };

  if (min && max) return `${symbol}${formatNum(min)} - ${symbol}${formatNum(max)}`;
  if (min) return `${symbol}${formatNum(min)}+`;
  if (max) return `Up to ${symbol}${formatNum(max)}`;
  return 'Not disclosed';
}

function getCurrencySymbol(currency: string): string {
  const symbols: Record<string, string> = {
    INR: '₹',
    USD: '$',
    EUR: '€',
    GBP: '£',
  };
  return symbols[currency] || currency + ' ';
}
