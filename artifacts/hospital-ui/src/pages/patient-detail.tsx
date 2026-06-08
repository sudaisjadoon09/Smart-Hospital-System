import React from "react";
import { useParams } from "wouter";
import { 
  useGetPatient, getGetPatientQueryKey,
  useGetPatientRiskScore, getGetPatientRiskScoreQueryKey,
  useListBills, getListBillsQueryKey
} from "@workspace/api-client-react";
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { StatusBadge } from "@/components/status-badge";
import { Skeleton } from "@/components/ui/skeleton";
import { Phone, Calendar, Droplet, User, Activity, FileText, AlertTriangle } from "lucide-react";

export default function PatientDetail() {
  const params = useParams();
  const id = params.id as string;

  const { data: patient, isLoading: isLoadingPatient } = useGetPatient(id, {
    query: { queryKey: getGetPatientQueryKey(id), enabled: !!id }
  });

  const { data: riskScore, isLoading: isLoadingRisk } = useGetPatientRiskScore(id, {
    query: { queryKey: getGetPatientRiskScoreQueryKey(id), enabled: !!id }
  });

  const { data: bills, isLoading: isLoadingBills } = useListBills({ patientId: id }, {
    query: { queryKey: getListBillsQueryKey({ patientId: id }), enabled: !!id }
  });

  if (isLoadingPatient) {
    return <div>Loading patient details...</div>;
  }

  if (!patient) {
    return <div>Patient not found.</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-start">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">{patient.name}</h1>
          <p className="text-muted-foreground mt-1 font-mono text-sm">ID: {patient.id}</p>
        </div>
        <StatusBadge status={patient.status} type="patient" />
      </div>

      <div className="grid gap-6 md:grid-cols-3">
        <Card className="col-span-2">
          <CardHeader>
            <CardTitle>Patient Information</CardTitle>
          </CardHeader>
          <CardContent className="grid gap-4 sm:grid-cols-2">
            <div className="flex items-center gap-3 text-sm">
              <User className="h-4 w-4 text-muted-foreground" />
              <span className="text-muted-foreground w-20">Age:</span>
              <span className="font-medium">{patient.age} years</span>
            </div>
            <div className="flex items-center gap-3 text-sm">
              <Phone className="h-4 w-4 text-muted-foreground" />
              <span className="text-muted-foreground w-20">Phone:</span>
              <span className="font-medium">{patient.phone}</span>
            </div>
            <div className="flex items-center gap-3 text-sm">
              <Droplet className="h-4 w-4 text-muted-foreground" />
              <span className="text-muted-foreground w-20">Blood:</span>
              <span className="font-medium">{patient.bloodGroup}</span>
            </div>
            <div className="flex items-center gap-3 text-sm">
              <Calendar className="h-4 w-4 text-muted-foreground" />
              <span className="text-muted-foreground w-20">Admitted:</span>
              <span className="font-medium">{new Date(patient.admissionDate).toLocaleDateString()}</span>
            </div>
            <div className="flex items-center gap-3 text-sm sm:col-span-2">
              <Activity className="h-4 w-4 text-muted-foreground" />
              <span className="text-muted-foreground w-20">Disease:</span>
              <span className="font-medium">{patient.disease}</span>
            </div>
            {patient.notes && (
              <div className="flex items-start gap-3 text-sm sm:col-span-2">
                <FileText className="h-4 w-4 text-muted-foreground shrink-0 mt-0.5" />
                <span className="text-muted-foreground w-20 shrink-0">Notes:</span>
                <span className="font-medium">{patient.notes}</span>
              </div>
            )}
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="pb-2">
            <CardTitle className="text-lg flex items-center gap-2">
              <AlertTriangle className="h-5 w-5 text-orange-500" />
              AI Risk Score
            </CardTitle>
          </CardHeader>
          <CardContent>
            {isLoadingRisk ? (
              <div className="space-y-2"><Skeleton className="h-10 w-full"/><Skeleton className="h-20 w-full"/></div>
            ) : riskScore ? (
              <div className="space-y-4">
                <div className="flex justify-between items-end">
                  <div className="text-4xl font-bold">{riskScore.score}<span className="text-lg text-muted-foreground font-normal">/100</span></div>
                  <StatusBadge status={riskScore.riskLevel} type="urgency" />
                </div>
                <div className="space-y-1">
                  <p className="text-xs font-semibold text-muted-foreground uppercase tracking-wider">Factors</p>
                  <ul className="text-sm space-y-1">
                    {riskScore.factors.map((factor, i) => (
                      <li key={i} className="flex items-start gap-2">
                        <span className="text-primary mt-1">•</span>
                        <span>{factor}</span>
                      </li>
                    ))}
                  </ul>
                </div>
                <div className="pt-2 border-t text-sm bg-muted/50 p-2 rounded-md">
                  <span className="font-medium block mb-1">Recommendation:</span>
                  {riskScore.recommendation}
                </div>
              </div>
            ) : (
              <p className="text-sm text-muted-foreground">No risk score available.</p>
            )}
          </CardContent>
        </Card>

        <Card className="col-span-full">
          <CardHeader>
            <CardTitle>Bills & Charges</CardTitle>
          </CardHeader>
          <CardContent>
            {isLoadingBills ? (
              <Skeleton className="h-20 w-full" />
            ) : bills && bills.length > 0 ? (
              <div className="space-y-4">
                {bills.map(bill => (
                  <div key={bill.id} className="flex justify-between items-center p-3 border rounded-md">
                    <div>
                      <p className="font-medium text-sm">Bill #{bill.id.slice(0, 8)}</p>
                      <p className="text-xs text-muted-foreground mt-1">Consultation: ${bill.consultationFee} | Medicine: ${bill.medicineCost} | Other: ${bill.otherCharges}</p>
                    </div>
                    <div className="flex items-center gap-4">
                      <div className="text-right">
                        <p className="font-bold text-lg">${bill.total}</p>
                      </div>
                      <StatusBadge status={bill.isPaid ? "true" : "false"} type="bill" />
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-sm text-muted-foreground">No bills found for this patient.</p>
            )}
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
