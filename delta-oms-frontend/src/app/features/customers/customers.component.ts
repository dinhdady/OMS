import { Component, OnInit } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { ConfirmationService, MessageService } from 'primeng/api';
import { Customer } from '../../core/models/customer.model';
import { CustomerService } from '../../core/services/customer.service';

@Component({
  selector: 'app-customers',
  templateUrl: './customers.component.html',
  styleUrls: ['./customers.component.scss']
})
export class CustomersComponent implements OnInit {
  customers: Customer[] = [];
  loading = false;
  saving = false;
  dialogVisible = false;
  selectedCustomer: Customer | null = null;

  readonly customerForm = this.fb.nonNullable.group({
    firstName: ['', Validators.required],
    lastName: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    phone: ['', Validators.required],
    address: [''],
    city: [''],
    state: [''],
    postalCode: [''],
    country: ['']
  });

  constructor(
    private readonly fb: FormBuilder,
    private readonly customerService: CustomerService,
    private readonly confirmationService: ConfirmationService,
    private readonly messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadCustomers();
  }

  loadCustomers(): void {
    this.loading = true;
    this.customerService.getAllCustomers().subscribe({
      next: customers => {
        this.customers = customers;
        this.loading = false;
      },
      error: error => {
        this.loading = false;
        this.messageService.add({ severity: 'error', summary: 'Customers error', detail: error.message });
      }
    });
  }

  openCreateDialog(): void {
    this.selectedCustomer = null;
    this.customerForm.reset();
    this.dialogVisible = true;
  }

  openEditDialog(customer: Customer): void {
    this.selectedCustomer = customer;
    this.customerForm.reset({
      firstName: customer.firstName,
      lastName: customer.lastName,
      email: customer.email,
      phone: customer.phone,
      address: customer.address || '',
      city: customer.city || '',
      state: customer.state || '',
      postalCode: customer.postalCode || '',
      country: customer.country || ''
    });
    this.dialogVisible = true;
  }

  saveCustomer(): void {
    if (this.customerForm.invalid) {
      this.customerForm.markAllAsTouched();
      return;
    }

    this.saving = true;
    const payload: Customer = this.customerForm.getRawValue();
    const request$ = this.selectedCustomer?.id
      ? this.customerService.updateCustomer(this.selectedCustomer.id, payload)
      : this.customerService.createCustomer(payload);

    request$.subscribe({
      next: () => {
        this.saving = false;
        this.dialogVisible = false;
        this.messageService.add({ severity: 'success', summary: 'Customer saved', detail: 'Customer record has been saved.' });
        this.loadCustomers();
      },
      error: error => {
        this.saving = false;
        this.messageService.add({ severity: 'error', summary: 'Save failed', detail: error.message });
      }
    });
  }

  confirmDelete(customer: Customer): void {
    if (!customer.id) {
      return;
    }

    this.confirmationService.confirm({
      message: `Delete ${this.fullName(customer)}?`,
      header: 'Delete Customer',
      icon: 'pi pi-exclamation-triangle',
      acceptButtonStyleClass: 'p-button-danger',
      accept: () => this.deleteCustomer(customer.id as number)
    });
  }

  fullName(customer: Customer): string {
    return `${customer.firstName} ${customer.lastName}`.trim();
  }

  fieldInvalid(name: keyof typeof this.customerForm.controls): boolean {
    const control = this.customerForm.controls[name];
    return control.invalid && (control.dirty || control.touched);
  }

  private deleteCustomer(id: number): void {
    this.customerService.deleteCustomer(id).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Customer deleted', detail: 'Customer record has been deleted.' });
        this.loadCustomers();
      },
      error: error => this.messageService.add({ severity: 'error', summary: 'Delete failed', detail: error.message })
    });
  }
}
