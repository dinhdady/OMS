export interface Product {
  id?: number;
  name: string;
  description?: string;
  price: number;
  stock: number;
  sku?: string;
  category?: string;
}

export interface ProductVariant {
  id: number;
  productId: number;
  productName: string;
  productSku?: string;
  variantName: string;
  sku: string;
  sellingPrice: number;
  stockQuantity: number;
  lowStockThreshold?: number;
  imageUrl?: string;
  status?: string;
  isLowStock?: boolean;
  isOutOfStock?: boolean;
}
