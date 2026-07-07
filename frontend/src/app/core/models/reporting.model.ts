export interface ThroughputReportRow {
  portCode: string;
  weekStart: string;
  manifestsProcessed: number;
  avgTimeToDecisionHours: number | null;
  flagResolutionRate: number | null;
  portAvgTimeToDecisionHours: number | null;
}
