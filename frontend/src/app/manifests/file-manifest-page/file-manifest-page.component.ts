import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { MatStepperModule } from '@angular/material/stepper';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { provideNativeDateAdapter } from '@angular/material/core';
import { ManifestService } from '../manifest.service';
import { ManifestFilingRequest } from '../../core/models/manifest.model';
import { ProblemDetail } from '../../core/models/problem-detail.model';

const HTS_CODE_PATTERN = /^\d{4}\.\d{2}\.\d{2}$/;
const COUNTRY_CODE_PATTERN = /^[A-Z]{2}$/;

@Component({
  selector: 'app-file-manifest-page',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatStepperModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatDatepickerModule,
  ],
  providers: [provideNativeDateAdapter()],
  templateUrl: './file-manifest-page.component.html',
  styleUrl: './file-manifest-page.component.scss',
})
export class FileManifestPageComponent {
  private readonly formBuilder = inject(FormBuilder);
  private readonly manifestService = inject(ManifestService);
  private readonly router = inject(Router);

  // manifestInfo and lineItems are separate step-scoped controls under one
  // root group — each mat-step's [stepControl] binds to just its own slice,
  // so filling line items doesn't block step 1's validity (and vice versa).
  // lineItems still needs to be reachable from the root for formArrayName.
  readonly manifestForm = this.formBuilder.group({
    manifestInfo: this.formBuilder.group({
      importerEin: ['', Validators.required],
      portCode: ['', [Validators.required, Validators.maxLength(10)]],
      arrivalDate: this.formBuilder.control<Date | null>(null, Validators.required),
    }),
    lineItems: this.formBuilder.array([this.createLineItemGroup()]),
  });

  readonly submitting = signal(false);
  readonly errorMessage = signal<string | null>(null);

  get manifestInfo(): FormGroup {
    return this.manifestForm.get('manifestInfo') as FormGroup;
  }

  get lineItems(): FormArray {
    return this.manifestForm.get('lineItems') as FormArray;
  }

  addLineItem(): void {
    this.lineItems.push(this.createLineItemGroup());
  }

  removeLineItem(index: number): void {
    if (this.lineItems.length > 1) {
      this.lineItems.removeAt(index);
    }
  }

  submit(): void {
    if (this.manifestForm.invalid) {
      this.manifestForm.markAllAsTouched();
      return;
    }

    const { manifestInfo, lineItems } = this.manifestForm.getRawValue();
    const request: ManifestFilingRequest = {
      importerEin: manifestInfo.importerEin!,
      portCode: manifestInfo.portCode!,
      arrivalDate: this.toIsoDate(manifestInfo.arrivalDate!),
      lineItems: lineItems as ManifestFilingRequest['lineItems'],
    };

    this.submitting.set(true);
    this.errorMessage.set(null);
    this.manifestService.file(request).subscribe({
      next: (manifest) => {
        this.router.navigate(['/manifests', manifest.entryNumber]);
      },
      error: (error: HttpErrorResponse) => {
        this.submitting.set(false);
        const problem = error.error as ProblemDetail | undefined;
        this.errorMessage.set(problem?.detail ?? 'Failed to file manifest. Please try again.');
      },
    });
  }

  private createLineItemGroup() {
    return this.formBuilder.group({
      htsCode: ['', [Validators.required, Validators.pattern(HTS_CODE_PATTERN)]],
      description: ['', Validators.required],
      quantity: [1, [Validators.required, Validators.min(1)]],
      declaredValue: [0, [Validators.required, Validators.min(0)]],
      countryOfOrigin: ['', [Validators.required, Validators.pattern(COUNTRY_CODE_PATTERN)]],
    });
  }

  private toIsoDate(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }
}
