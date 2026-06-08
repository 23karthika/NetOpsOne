import { Component, Inject, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';

@Component({
  selector:'app-review-plan-dialog',standalone:true,
  imports:[CommonModule,ReactiveFormsModule,MatDialogModule,MatFormFieldModule,MatInputModule,MatButtonModule,MatIconModule],
  templateUrl:'./review-plan-dialog.component.html',styleUrl:'./review-plan-dialog.component.css',
})
export class ReviewPlanDialog {
  private api=inject(ApiService); private snack=inject(MatSnackBar);
  private ref=inject(MatDialogRef<ReviewPlanDialog>); private fb=inject(FormBuilder);
  submitting=signal(false);
  form;
  constructor(@Inject(MAT_DIALOG_DATA) public data:{plan:any;decision:'APPROVED'|'REJECTED';approverId:number}) {
    this.form=this.fb.group({comments:['',data.decision==='REJECTED'?[Validators.required,Validators.minLength(5)]:[]]});
  }
  submit(){
    if(this.form.invalid){this.form.markAllAsTouched();return;}
    this.submitting.set(true);
    this.api.approveCapacityPlan(this.data.plan.planId,{approvedBy:this.data.approverId,status:this.data.decision,comments:this.form.value.comments?.trim()||(this.data.decision==='APPROVED'?'Approved.':'Rejected.')}).subscribe({
      next:()=>{this.submitting.set(false);this.ref.close(true);},
      error:(err:any)=>{this.submitting.set(false);this.snack.open(err?.error?.message??'Decision failed','OK',{duration:4000});},
    });
  }
}
