import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ContentPlaceholderComponent } from './content-placeholder';

describe('ContentPlaceholderComponent', () => {
  let component: ContentPlaceholderComponent;
  let fixture: ComponentFixture<ContentPlaceholderComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ContentPlaceholderComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(ContentPlaceholderComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});