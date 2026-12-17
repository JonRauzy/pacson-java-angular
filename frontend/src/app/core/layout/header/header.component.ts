import { Component } from '@angular/core';
import { signal } from '@angular/core';
import { LucideMenu } from '@lucide/angular';
import { MenuComponent } from '@shared/ui/menu/menu.component';

@Component({
  imports: [MenuComponent, LucideMenu],
  selector: 'app-header',
  styleUrl: './header.component.css',
  templateUrl: './header.component.html',
})
export class HeaderComponent {
  protected menuOpen = signal<boolean>(false);
}
