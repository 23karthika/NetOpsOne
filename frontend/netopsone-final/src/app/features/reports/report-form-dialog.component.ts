import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';
import { CurrentUserService } from '../../core/services/current-user.service';

@Component({
  selector:'app-report-form-dialog',standalone:true,
  imports:[CommonModule,ReactiveFormsModule,MatDialogModule,MatFormFieldModule,MatInputModule,MatSelectModule,MatButtonModule],
  templateUrl:'./report-form-dialog.component.html',styleUrl:'./report-form-dialog.component.css',
})
export class ReportFormDialog {
  private api=inject(ApiService); private snack=inject(MatSnackBar);
  private ref=inject(MatDialogRef<ReportFormDialog>);
  private currentUser=inject(CurrentUserService); private fb=inject(FormBuilder);
  form=this.fb.group({type:['INCIDENT',Validators.required],window:['30d',Validators.required],title:['']});
  typeDesc():string{const t=this.form.get('type')?.value;return t==='INCIDENT'?'Fault counts, MTTR, top sites':t==='CAPACITY'?'Plans, approvals, throughput vs target':t==='SLA'?'Tickets that met or breached SLA':'';}
  submit(){
    if(this.form.invalid){this.form.markAllAsTouched();return;}
    const id=this.currentUser.userId();if(!id){this.snack.open('User id not resolved','OK',{duration:3000});return;}
    const{type,window,title}=this.form.value;const params:any={window};if(title)params.title=title;
    const safe=(title||`${type}-${window}`).toLowerCase().replace(/[^a-z0-9]+/g,'-');
    this.api.generateReport({type,parametersJson:JSON.stringify(params),reportUri:`csv://${safe}-${Date.now()}`,generatedBy:id}).subscribe({next:()=>this.ref.close(true),error:(err:any)=>this.snack.open(err?.error?.message??'Failed','OK',{duration:4000})});
  }
}
