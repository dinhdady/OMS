export type OrderStatus = 'DRAFT' | 'PENDING' | 'CONFIRMED' | 'PROCESSING' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED';

export interface OrderSummary {
  id: number;
  orderCode: string;
  customerId: number;
  customerName: string;
  customerEmail?: string;
  totalAmount: number;
  paidAmount?: number;
  debtAmount?: number;
  status: OrderStatus | string;
  paymentStatus?: string;
  itemCount?: number;
  createdAt: string;
  statusDisplay?: string;
  paymentStatusDisplay?: string;
  isOverdue?: boolean;
}

export interface OrderItemRequest {
  productVariantId: number;
  quantity: number;
  discountAmount: number;
}

export interface CreateOrderRequest {
  customerId: number;
  assignedStaffId?: number;
  shippingAddressId: number;
  shippingFee: number;
  discountPercent: number;
  note?: string;
  internalNote?: string;
  items: OrderItemRequest[];
}

export interface OrderSearchParams {
  keyword?: string;
  status?: string;
  page: number;
  size: number;
  sortBy: string;
  sortDir: 'asc' | 'desc';
}
