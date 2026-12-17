import { TestBed } from '@angular/core/testing';
import { TbeService } from './tbe-service';

describe('TbeService', () => {
  let service: TbeService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TbeService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
