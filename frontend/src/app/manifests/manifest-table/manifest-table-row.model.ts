import { ManifestStatus, Severity } from '../../core/models/enums';

/**
 * A shape both `ManifestSummaryResponse` (full list) and `QueueItemResponse`
 * (dashboard "needs review" widget) satisfy, so this one table renders both.
 */
export interface ManifestTableRow {
  entryNumber: string;
  importerName: string;
  portCode: string;
  arrivalDate: string;
  declaredValue: number;
  createdAt: string;
  status?: ManifestStatus;
  highestSeverity?: Severity | null;
  unresolvedFlagCount?: number;
}
