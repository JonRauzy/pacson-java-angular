import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { TbeResponse } from '../model/TbeResponse';

@Injectable({ providedIn: 'root' })
export class TbeService {
    http = inject(HttpClient);

    getTbes() {
        const url = "http://localhost:8080/api/v1/tbe";
        return this.http.get<Array<TbeResponse>>(url);
    }
}
