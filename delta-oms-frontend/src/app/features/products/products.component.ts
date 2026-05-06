import { Component, OnInit } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { ConfirmationService, MessageService } from 'primeng/api';
import { Product } from '../../core/models/product.model';
import { ProductService } from '../../core/services/product.service';

@Component({
  selector: 'app-products',
  templateUrl: './products.component.html',
  styleUrls: ['./products.component.scss']
})
export class ProductsComponent implements OnInit {
  products: Product[] = [];
  loading = false;
  saving = false;
  dialogVisible = false;
  selectedProduct: Product | null = null;

  readonly productForm = this.fb.nonNullable.group({
    name: ['', Validators.required],
    sku: [''],
    description: [''],
    price: [0, [Validators.required, Validators.min(0)]],
    stock: [0, [Validators.required, Validators.min(0)]]
  });

  constructor(
    private readonly fb: FormBuilder,
    private readonly productService: ProductService,
    private readonly confirmationService: ConfirmationService,
    private readonly messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadProducts();
  }

  loadProducts(): void {
    this.loading = true;
    this.productService.getAllProducts().subscribe({
      next: products => {
        this.products = products;
        this.loading = false;
      },
      error: error => {
        this.loading = false;
        this.messageService.add({ severity: 'error', summary: 'Products error', detail: error.message });
      }
    });
  }

  openCreateDialog(): void {
    this.selectedProduct = null;
    this.productForm.reset({ name: '', sku: '', description: '', price: 0, stock: 0 });
    this.dialogVisible = true;
  }

  openEditDialog(product: Product): void {
    this.selectedProduct = product;
    this.productForm.reset({
      name: product.name,
      sku: product.sku || '',
      description: product.description || '',
      price: product.price,
      stock: product.stock
    });
    this.dialogVisible = true;
  }

  saveProduct(): void {
    if (this.productForm.invalid) {
      this.productForm.markAllAsTouched();
      return;
    }

    this.saving = true;
    const payload: Product = this.productForm.getRawValue();
    const request$ = this.selectedProduct?.id
      ? this.productService.updateProduct(this.selectedProduct.id, payload)
      : this.productService.createProduct(payload);

    request$.subscribe({
      next: () => {
        this.saving = false;
        this.dialogVisible = false;
        this.messageService.add({ severity: 'success', summary: 'Product saved', detail: 'Product record has been saved.' });
        this.loadProducts();
      },
      error: error => {
        this.saving = false;
        this.messageService.add({ severity: 'error', summary: 'Save failed', detail: error.message });
      }
    });
  }

  confirmDelete(product: Product): void {
    if (!product.id) {
      return;
    }

    this.confirmationService.confirm({
      message: `Delete ${product.name}?`,
      header: 'Delete Product',
      icon: 'pi pi-exclamation-triangle',
      acceptButtonStyleClass: 'p-button-danger',
      accept: () => this.deleteProduct(product.id as number)
    });
  }

  fieldInvalid(name: keyof typeof this.productForm.controls): boolean {
    const control = this.productForm.controls[name];
    return control.invalid && (control.dirty || control.touched);
  }

  private deleteProduct(id: number): void {
    this.productService.deleteProduct(id).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Product deleted', detail: 'Product record has been deleted.' });
        this.loadProducts();
      },
      error: error => this.messageService.add({ severity: 'error', summary: 'Delete failed', detail: error.message })
    });
  }
}
