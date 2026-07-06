import { ManifestStatus, ReviewDecision, Severity } from './enums';

export interface LineItemRequest {
  htsCode: string;
  description: string;
  quantity: number;
  declaredValue: number;
  countryOfOrigin: string;
}

export interface ManifestFilingRequest {
  importerEin: string;
  portCode: string;
  arrivalDate: string; // ISO date (yyyy-MM-dd)
  lineItems: LineItemRequest[];
}

export interface LineItemResponse {
  id: number;
  htsCode: string;
  description: string;
  quantity: number;
  declaredValue: number;
  countryOfOrigin: string;
}

export interface RiskFlagResponse {
  id: number;
  ruleId: string;
  severity: Severity;
  reason: string;
  resolved: boolean;
}

export interface ManifestSummaryResponse {
  entryNumber: string;
  importerName: string;
  portCode: string;
  arrivalDate: string;
  declaredValue: number;
  status: ManifestStatus;
  createdAt: string;
}

export interface ManifestDetailResponse {
  entryNumber: string;
  importerName: string;
  importerEin: string;
  portCode: string;
  arrivalDate: string;
  declaredValue: number;
  status: ManifestStatus;
  lineItems: LineItemResponse[];
  riskFlags: RiskFlagResponse[];
  createdAt: string;
}

export interface QueueItemResponse {
  entryNumber: string;
  importerName: string;
  portCode: string;
  arrivalDate: string;
  declaredValue: number;
  highestSeverity: Severity | null;
  unresolvedFlagCount: number;
  createdAt: string;
}

export interface DecisionRequest {
  decision: ReviewDecision;
  justification: string;
}
