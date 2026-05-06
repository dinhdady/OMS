import { Component, OnInit } from '@angular/core';
import { DashboardStatistics } from '../../core/models/dashboard.model';
import { OrderSearchParams, OrderSummary } from '../../core/models/order.model';
import { DashboardService } from '../../core/services/dashboard.service';
import { OrderService } from '../../core/services/order.service';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
  loading = false;
  orderLoading = false;
  searchKeyword = '';
  stats: DashboardStatistics = {
    totalCustomers: 0,
    totalProducts: 0,
    totalOrders: 0,
    totalRevenue: 0,
    completedOrders: 0
  };
  orders: OrderSummary[] = [];
  orderError = '';

  readonly orderParams: OrderSearchParams = {
    page: 0,
    size: 8,
    sortBy: 'createdAt',
    sortDir: 'desc'
  };

  constructor(
    private readonly dashboardService: DashboardService,
    private readonly orderService: OrderService
  ) {}

  ngOnInit(): void {
    this.loading = true;
    this.loadStatistics();
    this.loadOrders();
  }

  loadStatistics(): void {
    this.dashboardService.getStatistics().subscribe({
      next: stats => {
        this.stats = stats;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  loadOrders(): void {
    this.orderLoading = true;
    this.orderError = '';

    const params: OrderSearchParams = {
      ...this.orderParams,
      keyword: this.searchKeyword.trim() || undefined
    };

    this.orderService.searchOrders(params).subscribe({
      next: response => {
        this.orders = response.content ?? [];
        this.orderLoading = false;
      },
      error: error => {
        this.orderError = error?.message ?? 'Unable to load orders.';
        this.orderLoading = false;
      }
    });
  }

  onSearch(): void {
    this.orderParams.page = 0;
    this.loadOrders();
  }

  goToPreviousPage(): void {
    if (this.orderParams.page === 0 || this.orderLoading) {
      return;
    }
    this.orderParams.page -= 1;
    this.loadOrders();
  }

  goToNextPage(): void {
    if (this.orderLoading || this.orders.length < this.orderParams.size) {
      return;
    }
    this.orderParams.page += 1;
    this.loadOrders();
  }

  getStatusClasses(status: string | undefined): string {
    switch ((status ?? '').toUpperCase()) {
      case 'DELIVERED':
        return 'status-success';
      case 'CONFIRMED':
      case 'PROCESSING':
        return 'status-info';
      case 'PENDING':
      case 'DRAFT':
        return 'status-warning';
      case 'CANCELLED':
      case 'RETURNED':
        return 'status-danger';
      case 'SHIPPING':
      case 'SHIPPED':
        return 'status-accent';
      default:
        return 'status-neutral';
    }
  }

  formatStatus(status: string | undefined): string {
    return (status ?? 'UNKNOWN')
      .toLowerCase()
      .split('_')
      .map(part => part.charAt(0).toUpperCase() + part.slice(1))
      .join(' ');
  }

  trackByOrderId(_: number, order: OrderSummary): number {
    return order.id;
  }
}
