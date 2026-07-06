import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { switchMap } from 'rxjs';
import { ManifestService } from '../manifest.service';
import { DecisionRequest, ManifestDetailResponse } from '../../core/models/manifest.model';
import { ProblemDetail } from '../../core/models/problem-detail.model';
import { DecisionFormComponent } from '../decision-form/decision-form.component';

const LINE_ITEM_COLUMNS = ['htsCode', 'description', 'quantity', 'declaredValue', 'countryOfOrigin'];

@Component({
  selector: 'app-manifest-detail-page',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatTableModule,
    MatChipsModule,
    MatProgressSpinnerModule,
    DecisionFormComponent,
  ],
  templateUrl: './manifest-detail-page.component.html',
  styleUrl: './manifest-detail-page.component.scss',
})
export class ManifestDetailPageComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly manifestService = inject(ManifestService);

  readonly lineItemColumns = LINE_ITEM_COLUMNS;

  readonly manifest = signal<ManifestDetailResponse | null>(null);
  readonly loading = signal(true);
  readonly submittingDecision = signal(false);
  readonly decisionError = signal<string | null>(null);

  private entryNumber = '';

  ngOnInit(): void {
    this.route.paramMap.pipe(switchMap((params) => {
      this.entryNumber = params.get('entryNumber')!;
      this.loading.set(true);
      return this.manifestService.getByEntryNumber(this.entryNumber);
    })).subscribe((manifest) => {
      this.manifest.set(manifest);
      this.loading.set(false);
    });
  }

  submitDecision(request: DecisionRequest): void {
    this.submittingDecision.set(true);
    this.decisionError.set(null);
    this.manifestService.recordDecision(this.entryNumber, request).subscribe({
      next: (manifest) => {
        this.manifest.set(manifest);
        this.submittingDecision.set(false);
      },
      error: (error: HttpErrorResponse) => {
        this.submittingDecision.set(false);
        const problem = error.error as ProblemDetail | undefined;
        this.decisionError.set(problem?.detail ?? 'Failed to record decision. Please try again.');
      },
    });
  }
}
