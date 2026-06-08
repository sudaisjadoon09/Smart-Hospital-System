import React from "react";
import { useListBills, getListBillsQueryKey, useUpdateBill } from "@workspace/api-client-react";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Button } from "@/components/ui/button";
import { StatusBadge } from "@/components/status-badge";
import { Skeleton } from "@/components/ui/skeleton";
import { useQueryClient } from "@tanstack/react-query";
import { Receipt, CheckCircle } from "lucide-react";

export default function Bills() {
  const queryClient = useQueryClient();
  
  const { data: bills, isLoading } = useListBills({}, {
    query: { queryKey: getListBillsQueryKey({}) }
  });

  const updateMutation = useUpdateBill({
    mutation: {
      onSuccess: () => {
        queryClient.invalidateQueries({ queryKey: getListBillsQueryKey({}) });
      }
    }
  });

  const handleMarkPaid = (id: string) => {
    updateMutation.mutate({ id, data: { isPaid: true } });
  };

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Billing & Payments</h1>
          <p className="text-muted-foreground mt-1">Manage patient invoices and payments.</p>
        </div>
      </div>

      <div className="rounded-md border bg-card overflow-hidden">
        <Table>
          <TableHeader>
            <TableRow>
              <TableHead>Bill ID</TableHead>
              <TableHead>Patient</TableHead>
              <TableHead className="text-right">Consultation</TableHead>
              <TableHead className="text-right">Medicine</TableHead>
              <TableHead className="text-right">Other</TableHead>
              <TableHead className="text-right font-bold">Total</TableHead>
              <TableHead>Status</TableHead>
              <TableHead className="text-right">Actions</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {isLoading ? (
              Array.from({ length: 5 }).map((_, i) => (
                <TableRow key={i}>
                  <TableCell><Skeleton className="h-4 w-16" /></TableCell>
                  <TableCell><Skeleton className="h-4 w-32" /></TableCell>
                  <TableCell className="text-right"><Skeleton className="h-4 w-12 ml-auto" /></TableCell>
                  <TableCell className="text-right"><Skeleton className="h-4 w-12 ml-auto" /></TableCell>
                  <TableCell className="text-right"><Skeleton className="h-4 w-12 ml-auto" /></TableCell>
                  <TableCell className="text-right"><Skeleton className="h-4 w-16 ml-auto" /></TableCell>
                  <TableCell><Skeleton className="h-6 w-16 rounded-full" /></TableCell>
                  <TableCell className="text-right"><Skeleton className="h-8 w-24 ml-auto inline-block" /></TableCell>
                </TableRow>
              ))
            ) : bills && bills.length > 0 ? (
              bills.map((bill) => (
                <TableRow key={bill.id}>
                  <TableCell className="font-mono text-xs text-muted-foreground">
                    <div className="flex items-center gap-1">
                      <Receipt className="h-3 w-3" />
                      {bill.id.slice(0, 8)}
                    </div>
                  </TableCell>
                  <TableCell className="font-medium">{bill.patientName}</TableCell>
                  <TableCell className="text-right">${bill.consultationFee}</TableCell>
                  <TableCell className="text-right">${bill.medicineCost}</TableCell>
                  <TableCell className="text-right">${bill.otherCharges}</TableCell>
                  <TableCell className="text-right font-bold text-base">${bill.total}</TableCell>
                  <TableCell>
                    <StatusBadge status={bill.isPaid ? "true" : "false"} type="bill" />
                  </TableCell>
                  <TableCell className="text-right">
                    {!bill.isPaid ? (
                      <Button 
                        variant="outline" 
                        size="sm"
                        className="text-green-600 hover:text-green-700 hover:bg-green-50 border-green-200"
                        onClick={() => handleMarkPaid(bill.id)}
                        disabled={updateMutation.isPending}
                      >
                        <CheckCircle className="h-4 w-4 mr-1.5" />
                        Mark Paid
                      </Button>
                    ) : (
                      <span className="text-xs text-muted-foreground px-2">Settled</span>
                    )}
                  </TableCell>
                </TableRow>
              ))
            ) : (
              <TableRow>
                <TableCell colSpan={8} className="text-center h-24 text-muted-foreground">
                  No bills found.
                </TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </div>
    </div>
  );
}
