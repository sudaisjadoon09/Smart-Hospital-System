import React, { useState } from "react";
import { useListDoctors, getListDoctorsQueryKey, useCreateDoctor } from "@workspace/api-client-react";
import { Card, CardContent, CardHeader, CardTitle, CardDescription, CardFooter } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Avatar, AvatarFallback } from "@/components/ui/avatar";
import { Plus, Phone, DollarSign, CheckCircle2, XCircle } from "lucide-react";
import { useQueryClient } from "@tanstack/react-query";
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog";
import { Label } from "@/components/ui/label";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { useToast } from "@/hooks/use-toast";

export default function Doctors() {
  const { data: doctors, isLoading } = useListDoctors({}, {
    query: { queryKey: getListDoctorsQueryKey({}) }
  });
  const [isOpen, setIsOpen] = useState(false);

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Doctors</h1>
          <p className="text-muted-foreground mt-1">Hospital medical staff directory.</p>
        </div>
        <Dialog open={isOpen} onOpenChange={setIsOpen}>
          <DialogTrigger asChild>
            <Button>
              <Plus className="h-4 w-4 mr-2" />
              Add Doctor
            </Button>
          </DialogTrigger>
          <DialogContent>
            <DialogHeader>
              <DialogTitle>Register New Doctor</DialogTitle>
            </DialogHeader>
            <AddDoctorForm onSuccess={() => setIsOpen(false)} />
          </DialogContent>
        </Dialog>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
        {isLoading ? (
          Array.from({ length: 8 }).map((_, i) => (
            <Card key={i} className="animate-pulse">
              <CardHeader className="pb-2">
                <div className="h-12 w-12 rounded-full bg-muted mb-4" />
                <div className="h-5 w-3/4 bg-muted rounded" />
                <div className="h-4 w-1/2 bg-muted rounded mt-2" />
              </CardHeader>
              <CardContent>
                <div className="h-4 w-full bg-muted rounded" />
              </CardContent>
            </Card>
          ))
        ) : doctors && doctors.length > 0 ? (
          doctors.map(doctor => (
            <Card key={doctor.id} className="flex flex-col">
              <CardHeader className="pb-2 flex-row gap-4 items-start space-y-0">
                <Avatar className="h-12 w-12 border">
                  <AvatarFallback className="bg-primary/10 text-primary font-bold">
                    {doctor.name.split(" ").map(n => n[0]).join("").slice(0, 2).toUpperCase()}
                  </AvatarFallback>
                </Avatar>
                <div>
                  <CardTitle className="text-base">{doctor.name}</CardTitle>
                  <CardDescription className="text-primary font-medium mt-1">{doctor.specialization}</CardDescription>
                </div>
              </CardHeader>
              <CardContent className="flex-1 pb-2">
                <div className="text-sm space-y-2 text-muted-foreground mt-2">
                  <div className="flex items-center gap-2">
                    <Phone className="h-3.5 w-3.5" />
                    <span>{doctor.phone}</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <DollarSign className="h-3.5 w-3.5" />
                    <span>${doctor.consultationFee} Consultation</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <Badge variant="outline" className="font-normal text-xs">{doctor.department}</Badge>
                  </div>
                </div>
              </CardContent>
              <CardFooter className="pt-2 border-t bg-muted/20">
                <div className="flex items-center gap-2 w-full justify-between">
                  {doctor.available ? (
                    <span className="flex items-center gap-1 text-xs font-medium text-green-600 dark:text-green-500">
                      <CheckCircle2 className="h-3.5 w-3.5" /> Available
                    </span>
                  ) : (
                    <span className="flex items-center gap-1 text-xs font-medium text-red-600 dark:text-red-500">
                      <XCircle className="h-3.5 w-3.5" /> Unavailable
                    </span>
                  )}
                  <Button variant="ghost" size="sm" className="h-8 text-xs">View Profile</Button>
                </div>
              </CardFooter>
            </Card>
          ))
        ) : (
          <div className="col-span-full text-center py-12 text-muted-foreground">
            No doctors found.
          </div>
        )}
      </div>
    </div>
  );
}

function AddDoctorForm({ onSuccess }: { onSuccess: () => void }) {
  const queryClient = useQueryClient();
  const { toast } = useToast();
  const mutation = useCreateDoctor({
    mutation: {
      onSuccess: () => {
        queryClient.invalidateQueries({ queryKey: getListDoctorsQueryKey() });
        toast({ title: "Doctor added successfully" });
        onSuccess();
      },
      onError: () => {
        toast({ title: "Failed to add doctor", variant: "destructive" });
      }
    }
  });

  const handleSubmit = (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const fd = new FormData(e.currentTarget);
    mutation.mutate({
      data: {
        name: fd.get("name") as string,
        age: parseInt(fd.get("age") as string, 10),
        phone: fd.get("phone") as string,
        department: fd.get("department") as string,
        specialization: fd.get("specialization") as string,
        consultationFee: parseFloat(fd.get("consultationFee") as string),
        salary: parseFloat(fd.get("salary") as string),
        available: true,
      }
    });
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <div className="grid grid-cols-2 gap-4">
        <div className="space-y-2 col-span-2">
          <Label htmlFor="name">Dr. Name</Label>
          <Input id="name" name="name" required placeholder="Jane Smith" />
        </div>
        <div className="space-y-2">
          <Label htmlFor="age">Age</Label>
          <Input id="age" name="age" type="number" required placeholder="45" />
        </div>
        <div className="space-y-2">
          <Label htmlFor="phone">Phone Number</Label>
          <Input id="phone" name="phone" required placeholder="+1 555-9876" />
        </div>
        <div className="space-y-2">
          <Label htmlFor="department">Department</Label>
          <Select name="department" required>
            <SelectTrigger>
              <SelectValue placeholder="Select dept" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="Cardiology">Cardiology</SelectItem>
              <SelectItem value="Neurology">Neurology</SelectItem>
              <SelectItem value="Pediatrics">Pediatrics</SelectItem>
              <SelectItem value="Orthopedics">Orthopedics</SelectItem>
              <SelectItem value="General">General</SelectItem>
            </SelectContent>
          </Select>
        </div>
        <div className="space-y-2">
          <Label htmlFor="specialization">Specialization</Label>
          <Input id="specialization" name="specialization" required placeholder="Cardiologist" />
        </div>
        <div className="space-y-2">
          <Label htmlFor="consultationFee">Consultation Fee ($)</Label>
          <Input id="consultationFee" name="consultationFee" type="number" required placeholder="150" />
        </div>
        <div className="space-y-2">
          <Label htmlFor="salary">Salary ($)</Label>
          <Input id="salary" name="salary" type="number" required placeholder="120000" />
        </div>
      </div>
      <div className="flex justify-end pt-4">
        <Button type="submit" disabled={mutation.isPending}>
          {mutation.isPending ? "Adding..." : "Add Doctor"}
        </Button>
      </div>
    </form>
  );
}
