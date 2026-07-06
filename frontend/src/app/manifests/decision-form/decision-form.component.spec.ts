import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { DecisionFormComponent } from './decision-form.component';
import { DecisionRequest } from '../../core/models/manifest.model';

describe('DecisionFormComponent', () => {
  let fixture: ComponentFixture<DecisionFormComponent>;
  let component: DecisionFormComponent;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DecisionFormComponent, NoopAnimationsModule],
    }).compileComponents();

    fixture = TestBed.createComponent(DecisionFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('does not emit when the form is invalid', () => {
    const emitted: DecisionRequest[] = [];
    component.decisionSubmit.subscribe((value) => emitted.push(value));

    component.submit();

    expect(emitted.length).toBe(0);
    expect(component.form.get('decision')?.touched).toBeTrue();
    expect(component.form.get('justification')?.touched).toBeTrue();
  });

  it('emits the exact DecisionRequest shape when valid', () => {
    const emitted: DecisionRequest[] = [];
    component.decisionSubmit.subscribe((value) => emitted.push(value));

    component.form.setValue({ decision: 'CLEAR', justification: 'Reviewed and cleared' });
    component.submit();

    expect(emitted).toEqual([{ decision: 'CLEAR', justification: 'Reviewed and cleared' }]);
  });

  it('rejects a justification longer than 1000 characters', () => {
    component.form.setValue({ decision: 'HOLD', justification: 'x'.repeat(1001) });

    expect(component.form.get('justification')?.hasError('maxlength')).toBeTrue();
  });
});
