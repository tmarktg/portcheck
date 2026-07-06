import { ChangeDetectionStrategy, Component, inject, input, output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { ReviewDecision } from '../../core/models/enums';
import { DecisionRequest } from '../../core/models/manifest.model';

const DECISIONS: ReviewDecision[] = ['CLEAR', 'HOLD', 'REQUEST_INFO'];

@Component({
  selector: 'app-decision-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatFormFieldModule, MatSelectModule, MatInputModule, MatButtonModule],
  templateUrl: './decision-form.component.html',
  styleUrl: './decision-form.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DecisionFormComponent {
  private readonly formBuilder = inject(FormBuilder);

  readonly decisions = DECISIONS;
  readonly submitting = input(false);

  readonly decisionSubmit = output<DecisionRequest>();

  readonly form = this.formBuilder.group({
    decision: this.formBuilder.control<ReviewDecision | null>(null, Validators.required),
    justification: ['', [Validators.required, Validators.maxLength(1000)]],
  });

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { decision, justification } = this.form.getRawValue();
    this.decisionSubmit.emit({ decision: decision!, justification: justification! });
  }
}
