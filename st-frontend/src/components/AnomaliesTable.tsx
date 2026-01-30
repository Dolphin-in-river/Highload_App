import { useEffect, useState } from "react";
import type { PriceAnomaly } from "@/types";
import { fetchJson } from "@/api";
import clsx from "clsx";

export default function AnomaliesTable() {
  const [data, setData] = useState<PriceAnomaly[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchJson<PriceAnomaly[]>("/anomalies")
      .then(setData)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <p className="animate-pulse">Loading anomalies…</p>;
  if (error) return <p className="text-red-500">{error}</p>;

  return (
    <div className="bg-white shadow rounded-2xl p-6 overflow-auto">
      <h2 className="text-xl font-medium mb-4">Price Anomalies</h2>
      <table className="min-w-full text-sm">
        <thead>
          <tr className="text-left border-b">
            <th className="py-2 pr-4">Stock</th>
            <th className="py-2 pr-4">Share Cost</th>
            <th className="py-2 pr-4">Avg Cost</th>
            <th className="py-2 pr-4">Deviation %</th>
            <th className="py-2 pr-4">Timestamp</th>
          </tr>
        </thead>
        <tbody>
          {data.map((row) => (
            <tr key={row.id} className="border-b last:border-none">
              <td className="py-2 pr-4">{row.stockId}</td>
              <td className="py-2 pr-4">{row.shareCost}</td>
              <td className="py-2 pr-4">{Number(row.averageCost).toFixed(2)}</td>
              <td
                className={clsx("py-2 pr-4", row.deviationPercent > 0 ? "text-red-600" : "text-green-600")}
              >
                {Number(row.deviationPercent).toFixed(2)}%
              </td>
              <td className="py-2 pr-4">{new Date(row.timestamp).toLocaleString()}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}