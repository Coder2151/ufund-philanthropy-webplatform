import { Component } from '@angular/core';
import { NeedService, Need } from '../services/need.service';
import { Observable } from 'rxjs';

@Component({
  selector: 'app-need-search',
  templateUrl: './need-search.component.html'
})
export class NeedSearchComponent {
  results$?: Observable<Need[]>;
  q = '';
  constructor(private needSvc: NeedService) {}
  search() { this.results$ = this.needSvc.search(this.q); }
}
