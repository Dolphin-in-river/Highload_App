// Shared TypeScript types for API data
export interface ShareOperationEvent {
    id: string;
    stockId: number;
    operationType: string;
    operationCost: number;
    shareAmount: number;
    timestamp: number;
  }
  
  export interface PriceAnomaly {
    id: string;
    stockId: number;
    shareCost: number;
    averageCost: number;
    deviationPercent: number;
    timestamp: number;
  }
  
  export interface LargeVolumeTrade {
    id: string;
    stockId: number;
    shareAmount: number;
    timestamp: number;
  }
  