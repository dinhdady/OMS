export interface ShippingAddress {
  id: number;
  customerId: number;
  label?: string;
  recipientName: string;
  phone: string;
  province?: string;
  district?: string;
  ward?: string;
  streetAddress: string;
  isDefault?: boolean;
}
