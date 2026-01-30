import { NavLink } from "react-router-dom";
import { ActivitySquare, LineChart, History } from "lucide-react";
import clsx from "clsx";

export default function Navbar() {
   const linkClass = ({ isActive }: { isActive: boolean }) =>
     clsx(
       "flex items-center gap-2 px-3 py-1.5 rounded-lg text-sm font-medium transition-colors",
       isActive
         ? "bg-black text-white shadow" // ✅ тёмный текст на светлом фоне
         : "text-slate-700 hover:bg-primary-50"
     );

  return (
    <header className="sticky top-0 z-50 bg-white/80 backdrop-blur border-b">
      <nav className="container mx-auto flex items-center justify-between p-4">
        
        <NavLink to="/anomalies">
          <h1 className="text-2xl font-bold text-slate-900 tracking-tight">
            SimpleTrade <span className="text-primary-600">Inc.</span>
          </h1>
        </NavLink>
    
        <ul className="flex gap-3">
          <li>
            <NavLink className={linkClass} to="/anomalies">
              <ActivitySquare size={16} /> Anomalies
            </NavLink>
          </li>
          <li>
            <NavLink className={linkClass} to="/large-trades">
              <LineChart size={16} /> Large Trades
            </NavLink>
          </li>
          <li>
            <NavLink className={linkClass} to="/history">
              <History size={16} /> History
            </NavLink>
          </li>
        </ul>
      </nav>
    </header>
  );
}
