import React from "react";
import { Badge } from "@/components/ui/badge";

export function StatusBadge({ status, type = "patient" }: { status: string, type?: "patient" | "appointment" | "bill" | "urgency" }) {
  if (type === "patient") {
    switch (status) {
      case "ADMITTED":
        return <Badge variant="default" className="bg-orange-500 hover:bg-orange-600 text-white">Admitted</Badge>;
      case "DISCHARGED":
        return <Badge variant="outline" className="text-muted-foreground">Discharged</Badge>;
      case "OUTPATIENT":
        return <Badge variant="secondary" className="bg-blue-100 text-blue-800 hover:bg-blue-200 dark:bg-blue-900/30 dark:text-blue-300">Outpatient</Badge>;
      default:
        return <Badge variant="outline">{status}</Badge>;
    }
  }

  if (type === "appointment") {
    switch (status) {
      case "PENDING":
        return <Badge variant="secondary" className="bg-yellow-100 text-yellow-800 hover:bg-yellow-200 dark:bg-yellow-900/30 dark:text-yellow-300">Pending</Badge>;
      case "CONFIRMED":
        return <Badge variant="default" className="bg-green-500 hover:bg-green-600 text-white">Confirmed</Badge>;
      case "CANCELLED":
        return <Badge variant="destructive">Cancelled</Badge>;
      default:
        return <Badge variant="outline">{status}</Badge>;
    }
  }

  if (type === "bill") {
    return status === "true" || status === true ? (
      <Badge variant="default" className="bg-green-500 hover:bg-green-600 text-white">Paid</Badge>
    ) : (
      <Badge variant="destructive">Unpaid</Badge>
    );
  }

  if (type === "urgency") {
    switch (status) {
      case "LOW":
        return <Badge variant="default" className="bg-green-500 hover:bg-green-600 text-white">Low</Badge>;
      case "MEDIUM":
        return <Badge variant="default" className="bg-yellow-500 hover:bg-yellow-600 text-white">Medium</Badge>;
      case "HIGH":
        return <Badge variant="default" className="bg-orange-500 hover:bg-orange-600 text-white">High</Badge>;
      case "EMERGENCY":
        return <Badge variant="destructive">Emergency</Badge>;
      default:
        return <Badge variant="outline">{status}</Badge>;
    }
  }

  return <Badge variant="outline">{status}</Badge>;
}
