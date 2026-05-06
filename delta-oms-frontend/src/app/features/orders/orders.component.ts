import { Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormControl, FormGroup, Validators } from '@angular/forms';
import { ConfirmationService, MessageService, SelectItem } from 'primeng/api';
import { TableLazyLoadEvent } from 'primeng/table';
import { Customer } from '../../core/models/customer.model';
import { CreateOrderRequest, OrderSummary } from '../../core/models/order.model';
import { ProductVariant } from '../../core/models/product.model';
import { CustomerService } from '../../core/services/customer.service';
import { OrderService } from '../../core/services/order.service';
import { ProductService } from '../../core/services/product.service';
import { ShippingAddressService } from '../../core/services/shipping-address.service';

type OrderItemForm = FormGroup<{
  productVariantId: FormControl<number | null>;
  quantity: FormControl<number>;
  price: FormControl<number>;
}>;

@Component({
  selector: 'app-orders',
  templateUrl: './orders.component.html',
  styleUrls: ['./orders.component.scss']
})
export class OrdersComponent implements OnInit {
  orders: OrderSummary[] = [];
  customers: Customer[] = [];
  variants: ProductVariant[] = [];
  customerOptions: SelectItem<number>[] = [];
  variantOptions: SelectItem<number>[] = [];
  statusOptions: SelectItem<string>[] = [
    { label: 'Pending', value: 'PENDING' },
    { label: 'Confirmed', value: 'CONFIRMED' },
    { label: 'Processing', value: 'PROCESSING' },
    { label: 'Shipped', value: 'SHIPPED' },
    { label: 'Delivered', value: 'DELIVERED' },
    { label: 'Cancelled', value: 'CANCELLED' }
  ];

  loading = false;
  saving = false;
  dialogVisible = false;
  viewDialogVisible = false;
  statusDialogVisible = false;
  selectedOrder: OrderSummary | null = null;
  selectedOrderDetail: unknown = null;
  totalRecords = 0;
  keyword = '';
  currentPage = 0;
  currentRows = 10;
  currentSortBy = 'createdAt';
  currentSortDir: 'asc' | 'desc' = 'desc';

  readonly orderForm = this.fb.group({
    customerId: this.fb.control<number | null>(null, Validators.required),
    note: this.fb.nonNullable.control(''),
    items: this.fb.array<OrderItemForm>([])
  });

  readonly statusForm = this.fb.nonNullable.group({
    status: ['PENDING', Validators.required]
  });

  constructor(
    private readonly fb: FormBuilder,
    private readonly orderService: OrderService,
    private readonly customerService: CustomerService,
    private readonly productService: ProductService,
    private readonly shippingAddressService: ShippingAddressService,
    private readonly confirmationService: ConfirmationService,
    private readonly messageService: MessageService
  ) {}

  get itemRows(): FormArray<OrderItemForm> {
    return this.orderForm.controls.items;
  }

  ngOnInit(): void {
    this.loadLookups();
    this.loadOrders();
  }

  loadOrders(event?: TableLazyLoadEvent): void {
    if (event) {
      this.currentRows = event.rows || 10;
      this.currentPage = Math.floor((event.first || 0) / this.currentRows);
      this.currentSortBy = typeof event.sortField === 'string' ? event.sortField : 'createdAt';
      this.currentSortDir = event.sortOrder === 1 ? 'asc' : 'desc';
    }

    this.loading = true;
    this.orderService.searchOrders({
      keyword: this.keyword,
      page: this.currentPage,
      size: this.currentRows,
      sortBy: this.currentSortBy,
      sortDir: this.currentSortDir
    }).subscribe({
      next: page => {
        this.orders = page.content;
        this.totalRecords = page.totalElements;
        this.loading = false;
      },
      error: error => {
        this.loading = false;
        this.messageService.add({ severity: 'error', summary: 'Orders error', detail: error.message });
      }
    });
  }

  openCreateDialog(): void {
    this.orderForm.reset({ customerId: null, note: '' });
    this.itemRows.clear();
    this.addItemRow();
    this.dialogVisible = true;
  }

  addItemRow(): void {
    this.itemRows.push(this.fb.group({
      productVariantId: this.fb.control<number | null>(null, Validators.required),
      quantity: this.fb.nonNullable.control(1, [Validators.required, Validators.min(1)]),
      price: this.fb.nonNullable.control({ value: 0, disabled: true }, Validators.min(0))
    }));
  }

  removeItemRow(index: number): void {
    if (this.itemRows.length > 1) {
      this.itemRows.removeAt(index);
    }
  }

  onVariantChange(index: number): void {
    const row = this.itemRows.at(index);
    const variantId = row.controls.productVariantId.value;
    const variant = this.variants.find(item => item.id === variantId);
    row.controls.price.setValue(variant?.sellingPrice || 0);
  }

  saveOrder(): void {
    if (this.orderForm.invalid) {
      this.orderForm.markAllAsTouched();
      return;
    }

    const customerId = this.orderForm.controls.customerId.value;
    if (!customerId) {
      return;
    }

    this.saving = true;
    this.shippingAddressService.getDefaultShippingAddress(customerId).subscribe({
      next: address => {
        const payload: CreateOrderRequest = {
          customerId,
          shippingAddressId: address.id,
          shippingFee: 0,
          discountPercent: 0,
          note: this.orderForm.controls.note.value || undefined,
          items: this.itemRows.controls.map(row => ({
            productVariantId: row.controls.productVariantId.value as number,
            quantity: row.controls.quantity.value,
            discountAmount: 0
          }))
        };

        this.orderService.createOrder(payload).subscribe({
          next: () => {
            this.saving = false;
            this.dialogVisible = false;
            this.messageService.add({ severity: 'success', summary: 'Order created', detail: 'Order has been created.' });
            this.loadOrders();
          },
          error: error => {
            this.saving = false;
            this.messageService.add({ severity: 'error', summary: 'Create failed', detail: error.message });
          }
        });
      },
      error: error => {
        this.saving = false;
        this.messageService.add({ severity: 'error', summary: 'Shipping address required', detail: error.message });
      }
    });
  }

  viewOrder(order: OrderSummary): void {
    this.selectedOrder = order;
    this.selectedOrderDetail = null;
    this.viewDialogVisible = true;
    this.orderService.getOrderById(order.id).subscribe({
      next: detail => this.selectedOrderDetail = detail,
      error: error => this.messageService.add({ severity: 'error', summary: 'Order detail error', detail: error.message })
    });
  }

  openStatusDialog(order: OrderSummary): void {
    this.selectedOrder = order;
    this.statusForm.reset({ status: String(order.status || 'PENDING') });
    this.statusDialogVisible = true;
  }

  updateStatus(): void {
    if (!this.selectedOrder || this.statusForm.invalid) {
      return;
    }

    this.saving = true;
    this.orderService.updateOrderStatus(this.selectedOrder.id, this.statusForm.controls.status.value).subscribe({
      next: () => {
        this.saving = false;
        this.statusDialogVisible = false;
        this.messageService.add({ severity: 'success', summary: 'Status updated', detail: 'Order status has been updated.' });
        this.loadOrders();
      },
      error: error => {
        this.saving = false;
        this.messageService.add({ severity: 'error', summary: 'Update failed', detail: error.message });
      }
    });
  }

  confirmCancel(order: OrderSummary): void {
    this.confirmationService.confirm({
      message: `Cancel order ${order.orderCode || order.id}?`,
      header: 'Cancel Order',
      icon: 'pi pi-exclamation-triangle',
      acceptButtonStyleClass: 'p-button-danger',
      accept: () => this.cancelOrder(order.id)
    });
  }

  statusSeverity(status: string): 'success' | 'secondary' | 'info' | 'warning' | 'danger' | 'contrast' {
    const normalized = status?.toUpperCase();
    if (normalized === 'DELIVERED') {
      return 'success';
    }
    if (normalized === 'CANCELLED') {
      return 'danger';
    }
    if (normalized === 'SHIPPED' || normalized === 'CONFIRMED') {
      return 'info';
    }
    if (normalized === 'PROCESSING') {
      return 'warning';
    }
    return 'secondary';
  }

  variantLabel(variant: ProductVariant): string {
    return `${variant.productName} - ${variant.variantName} (${variant.sku})`;
  }

  private loadLookups(): void {
    this.customerService.getAllCustomers().subscribe({
      next: customers => {
        this.customers = customers;
        this.customerOptions = customers
          .filter(customer => !!customer.id)
          .map(customer => ({ label: `${customer.firstName} ${customer.lastName}`.trim(), value: customer.id as number }));
      },
      error: error => this.messageService.add({ severity: 'error', summary: 'Customer lookup error', detail: error.message })
    });

    this.productService.getProductVariants('', 200).subscribe({
      next: page => {
        this.variants = page.content;
        this.variantOptions = page.content.map(variant => ({ label: this.variantLabel(variant), value: variant.id }));
      },
      error: error => this.messageService.add({ severity: 'error', summary: 'Product lookup error', detail: error.message })
    });
  }

  private cancelOrder(id: number): void {
    this.orderService.cancelOrder(id, 'Cancelled from Delta OMS UI').subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Order cancelled', detail: 'Order has been cancelled.' });
        this.loadOrders();
      },
      error: error => this.messageService.add({ severity: 'error', summary: 'Cancel failed', detail: error.message })
    });
  }
}
