import { Route, Routes, Navigate } from "react-router-dom";
import Navbar from "./components/Navbar";
import AnomaliesTable from "./components/AnomaliesTable";
import LargeTradesTable from "./components/LargeTradesTable";
import HistoryChart from "./components/HistoryChart";
import StatsCard from "./components/StatsCard";

export default function App() {
  return (
    <div className="min-h-screen flex flex-col">
      <Navbar />
      <main className="flex-grow container mx-auto p-6 space-y-10">
        <StatsCard />
        <Routes>
          <Route path="/anomalies" element={<AnomaliesTable />} />
          <Route path="/large-trades" element={<LargeTradesTable />} />
          <Route path="/history" element={<HistoryChart />} />
          <Route path="*" element={<Navigate to="/anomalies" replace />} />
        </Routes>
      </main>
      <footer className="text-center p-4 text-sm text-slate-500">IoT Trading Dashboard © 2025</footer>
    </div>
  );
}