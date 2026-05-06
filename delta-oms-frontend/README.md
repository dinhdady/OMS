# Delta OMS Frontend

Frontend application for Delta Order Management System (OMS) built with Angular.

## Tech Stack

- **Angular 17** - UI framework
- **TypeScript** - Type safety
- **Angular Material** - UI component library
- **Angular CDK** - Component Development Kit
- **RxJS** - Reactive programming
- **Moment.js** - Date/time handling
- **Chart.js + ng2-charts** - Data visualization

## Getting Started

### Prerequisites

- Node.js 18+
- npm or yarn

### Installation

```bash
# Install dependencies
npm install
```

### Development

```bash
# Start development server
ng serve
```

The application will be available at `http://localhost:4200`

### Build

```bash
# Build for production
ng build
```

### Preview

```bash
# Preview production build
ng serve --configuration production
```

## Project Structure

```
delta-oms-frontend/
├── src/
│   ├── app/
│   │   ├── core/           # Core services, guards, interceptors
│   │   ├── shared/         # Shared components, pipes, directives
│   │   ├── features/       # Feature modules
│   │   │   ├── auth/       # Authentication module
│   │   │   ├── dashboard/  # Dashboard module
│   │   │   ├── orders/     # Order management module
│   │   │   ├── products/   # Product management module
│   │   │   ├── customers/  # Customer management module
│   │   │   ├── inventory/  # Inventory management module
│   │   │   └── users/      # User management module
│   │   ├── app.module.ts   # Root module
│   │   ├── app.component.* # Root component
│   │   └── app-routing.module.ts # Routing configuration
│   ├── assets/             # Static assets
│   ├── environments/       # Environment configurations
│   ├── index.html         # HTML template
│   ├── main.ts            # Entry point
│   └── styles.scss        # Global styles
├── angular.json           # Angular CLI configuration
├── tsconfig.json          # TypeScript configuration
├── package.json           # Dependencies
└── README.md              # This file
```

## API Configuration

The frontend will connect to the backend API. Configure the API base URL in `src/environments/environment.ts`:

```typescript
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api'
};
```

## Available Scripts

- `ng serve` - Start development server
- `ng build` - Build for production
- `ng test` - Run unit tests
- `ng lint` - Run linting

## Features

- [x] Authentication (Login/Logout)
- [ ] Dashboard with statistics
- [ ] Order management
- [ ] Product management
- [ ] Customer management
- [ ] Inventory management
- [ ] Payment tracking
- [ ] Shipment tracking
- [ ] User management

## Development Notes

- The project uses lazy loading for feature modules to improve performance
- All API calls should go through a centralized HTTP interceptor
- State management can be implemented using RxJS BehaviorSubjects or NgRx
- Follow Angular best practices and style guide
