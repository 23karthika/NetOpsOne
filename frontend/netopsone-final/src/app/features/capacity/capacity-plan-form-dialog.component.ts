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
  selector: 'app-capacity-plan-form-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  templateUrl: './capacity-plan-form-dialog.component.html',
  styleUrl: './capacity-plan-form-dialog.component.css',
})
export class CapacityPlanFormDialog implements OnInit {
  private api=inject(ApiService); private snack=inject(MatSnackBar);
  private ref=inject(MatDialogRef<CapacityPlanFormDialog>);
  private currentUser=inject(CurrentUserService); private fb=inject(FormBuilder);

  sites=signal<any[]>([]); nodes=signal<any[]>([]); interfaces=signal<any[]>([]);

  form=this.fb.group({
    siteId:[null as number|null,Validators.required],
    nodeId:[null as number|null,Validators.required],
    interfaceId:[null as number|null,Validators.required],
    currentCapacity:[null as number|null,[Validators.required,Validators.min(1)]],
    proposedCapacity:[null as number|null,[Validators.required,Validators.min(1)]],
    reason:['', [Validators.required,Validators.minLength(10)]],
  });

  ngOnInit() {
    this.api.sites().subscribe({next:s=>this.sites.set(s),error:()=>{}});
    this.form.get('siteId')!.valueChanges.subscribe(siteId=>{
      this.form.patchValue({nodeId:null,interfaceId:null}); this.nodes.set([]); this.interfaces.set([]);
      if(siteId) this.api.nodesBySite(siteId).subscribe({next:n=>this.nodes.set(n),error:()=>{}});
    });
    this.form.get('nodeId')!.valueChanges.subscribe(nodeId=>{
      this.form.patchValue({interfaceId:null}); this.interfaces.set([]);
      if(nodeId) this.api.interfacesByNode(nodeId).subscribe({next:i=>this.interfaces.set(i),error:()=>{}});
    });
  }

  submit() {
    if(this.form.invalid){this.form.markAllAsTouched();return;}
    const userId=this.currentUser.userId();
    if(!userId){this.snack.open('User id not resolved','OK',{duration:3000});return;}
    const {siteId,interfaceId,currentCapacity,proposedCapacity,reason}=this.form.value;
    this.api.createCapacityPlan({siteId,interfaceId,currentCapacity,proposedCapacity,reason,requestedBy:userId}).subscribe({
      next:()=>this.ref.close(true),
      error:(err:any)=>this.snack.open(err?.error?.message??'Submission failed','OK',{duration:4000}),
    });
  }
}
