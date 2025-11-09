/**
 * PriorityBadgeComponent — small visual indicator for priority.
 * @version 1.0
 * @author CJ Refsnider
 */
import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-priority-badge',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './priority-badge.component.html',
  styleUrls: ['./priority-badge.component.css']
})
export class PriorityBadgeComponent {
  @Input() priority: 'CRITICAL' | 'HIGH' | 'MEDIUM' = 'MEDIUM';
}
