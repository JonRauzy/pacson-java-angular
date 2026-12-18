import { Component, output } from '@angular/core';
import menuConfig from "@core/layout/menu.config.json";
import { LucideX } from '@lucide/angular';
@Component({
  imports: [LucideX],
  selector: 'app-menu',
  styleUrl: './menu.component.css',
  templateUrl: './menu.component.html',
})
export class MenuComponent {
  protected menu = menuConfig;
  close = output<void>();
}
