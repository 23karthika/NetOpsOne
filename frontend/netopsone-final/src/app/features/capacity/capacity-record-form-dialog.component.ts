import { Component, OnInit, inject, signal } from '@angular/core';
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
  selector:'app-capacity-record-form-dialog',standalone:true,
  imports:[CommonModule,ReactiveFormsModule,MatDialogModule,MatFormFieldModule,MatInputModule,MatSelectModule,MatButtonModule],
  templateUrl:'./capacity-record-form-dialog.component.html',
  styleUrl:'./capacity-record-form-dialog.component.css',
})
export class CapacityRecordFormDialog implements OnInit {
  private api=inject(ApiService); private snack=inject(MatSnackBar);
  private ref=inject(MatDialogRef<CapacityRecordFormDialog>);
  private currentUser=inject(CurrentUserService); private fb=inject(FormBuilder);
  sites=signal<any[]>([]); nodes=signal<any[]>([]); interfaces=signal<any[]>([]);
  form=this.fb.group({siteId:[null as number|null,Validators.required],nodeId:[null as number|null,Validators.required],interfaceId:[null as number|null,Validators.required],measuredCapacityMbps:[null as number|null,[Validators.required,Validators.min(1)]]});
  ngOnInit() {
    this.api.sites().subscribe({next:s=>this.sites.set(s),error:()=>{}});
    this.form.get('siteId')!.valueChanges.subscribe(siteId=>{this.form.patchValue({nodeId:null,interfaceId:null});this.nodes.set([]);this.interfaces.set([]);if(siteId)this.api.nodesBySite(siteId).subscribe({next:n=>this.nodes.set(n),error:()=>{}});});
    this.form.get('nodeId')!.valueChanges.subscribe(nodeId=>{this.form.patchValue({interfaceId:null});this.interfaces.set([]);if(nodeId)this.api.interfacesByNode(nodeId).subscribe({next:i=>this.interfaces.set(i),error:()=>{}});});
  }
  submit() {
    if(this.form.invalid){this.form.markAllAsTouched();return;}
    const id=this.currentUser.userId();if(!id){this.snack.open('User id not resolved','OK',{duration:3000});return;}
    const{siteId,interfaceId,measuredCapacityMbps}=this.form.value;
    this.api.createCapacityRecord({siteId,interfaceId,measuredCapacityMbps,recordedBy:id}).subscribe({next:()=>this.ref.close(true),error:(err:any)=>this.snack.open(err?.error?.message??'Failed','OK',{duration:4000})});
  }
}
