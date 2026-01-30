import { useState } from "react";
import { fetchJson } from "@/api";
import type { ShareOperationEvent } from "@/types";
import {
  LineChart as RLineChart,
  Line,
  CartesianGrid,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer,
} from "recharts";

export default function HistoryChart() {
  const [stockId, setStockId] = useState(1);
  const [days, setDays] = useState(1);
  const [data, setData] = useState<ShareOperationEvent[]>([]);

  async function load() {
    const end = Date.now();
    const start = end - days * 86400 * 1000;
    const res = await fetchJson<ShareOperationEvent[]>("/history", {
      stockId,
      start,
      end,
    });
    setData(res.sort((a, b) => a.timestamp - b.timestamp));
  }

  return (
    <div className="bg-white rounded-3xl shadow-xl p-6">
      <div className="flex gap-4 flex-wrap mb-4">
        <label className="flex flex-col">
          <span className="text-xs">Stock ID</span>
          <input
            type="number"
            value={stockId}
            onChange={(e) => setStockId(Number(e.target.value))}
            className="mt-1 rounded px-2 py-1 border"
          />
        </label>
        <label className="flex flex-col">
          <span className="text-xs">Period (days)</span>
          <input
            type="number"
            value={days}
            onChange={(e) => setDays(Number(e.target.value))}
            className="mt-1 rounded px-2 py-1 border"
          />
        </label>
        <button
          onClick={load}
          className="self-end bg-primary-600 text-black font-semibold px-4 py-2 rounded-xl shadow hover:bg-primary-700 transition-colors"
        >
          Load history
        </button>
      </div>
      {data.length > 0 ? (
        <ResponsiveContainer width="100%" height={400}>
          <RLineChart data={data} margin={{ top: 10, right: 20, bottom: 10, left: 0 }}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis
              dataKey="timestamp"
              tickFormatter={(t) => new Date(t).toLocaleTimeString()}
              minTickGap={40}
            />
            <YAxis dataKey="operationCost" />
            <Tooltip
              labelFormatter={(label) => new Date(Number(label)).toLocaleString()}
              // eslint-disable-next-line @typescript-eslint/no-unused-vars
              formatter={(value: number, _name) => [value, "Cost"]}
            />
            <Line type="monotone" dataKey="operationCost" stroke="#3b82f6" dot={false} />
          </RLineChart>
        </ResponsiveContainer>
      ) : (
        <p className="text-center text-slate-500">No data loaded</p>
      )}
    </div>
  );
}
