import { Component, inject, OnInit, signal } from '@angular/core';
import { TbeService } from './service/tbe-service';
import { TbeResponse } from './model/TbeResponse';

@Component({
  imports: [],
  selector: 'app-to-be-erased',
  styleUrl: './to-be-erased.css',
  templateUrl: './to-be-erased.html',
})
export class ToBeErased implements OnInit {
  tbeService: TbeService = inject(TbeService);
  tbeList = signal<Array<TbeResponse>>([]);

  ngOnInit(): void {
    this.tbeService
      .getTbes()
      .subscribe((tbes) => {
        this.tbeList.set(tbes);
      })
  }
}
