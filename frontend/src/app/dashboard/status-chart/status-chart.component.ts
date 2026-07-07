import {
  AfterViewInit,
  ChangeDetectionStrategy,
  Component,
  ElementRef,
  OnDestroy,
  ViewChild,
  effect,
  input,
} from '@angular/core';
import { Chart, registerables } from 'chart.js';

Chart.register(...registerables);

@Component({
  selector: 'app-status-chart',
  standalone: true,
  template: '<canvas #canvas></canvas>',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class StatusChartComponent implements AfterViewInit, OnDestroy {
  @ViewChild('canvas') private readonly canvasRef!: ElementRef<HTMLCanvasElement>;

  readonly labels = input<string[]>([]);
  readonly data = input<number[]>([]);
  readonly label = input('Manifests processed');

  private chart: Chart | null = null;
  private viewReady = false;

  constructor() {
    effect(() => {
      // Re-read inputs so this effect reruns whenever they change.
      const labels = this.labels();
      const data = this.data();
      const label = this.label();
      if (this.viewReady) {
        this.render(labels, data, label);
      }
    });
  }

  ngAfterViewInit(): void {
    this.viewReady = true;
    this.render(this.labels(), this.data(), this.label());
  }

  ngOnDestroy(): void {
    this.chart?.destroy();
  }

  private render(labels: string[], data: number[], label: string): void {
    if (this.chart) {
      this.chart.data.labels = labels;
      this.chart.data.datasets[0].data = data;
      this.chart.data.datasets[0].label = label;
      this.chart.update();
      return;
    }

    this.chart = new Chart(this.canvasRef.nativeElement, {
      type: 'bar',
      data: {
        labels,
        datasets: [{ label, data, backgroundColor: '#3f51b5' }],
      },
      options: {
        responsive: true,
        scales: { y: { beginAtZero: true, ticks: { precision: 0 } } },
      },
    });
  }
}
