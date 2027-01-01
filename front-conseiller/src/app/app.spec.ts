import { TestBed } from '@angular/core/testing';
import { App } from './app';

describe('App', () => {
  it("affiche le nom de l'application", () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('CréditFlow');
  });
});
