import React from "react";
import { Link, useLocation } from "wouter";
import {
  Sidebar,
  SidebarContent,
  SidebarHeader,
  SidebarMenu,
  SidebarMenuButton,
  SidebarMenuItem,
  SidebarProvider,
  SidebarTrigger,
  SidebarFooter,
} from "@/components/ui/sidebar";
import { Activity, Users, UserRound, Calendar, CreditCard, Stethoscope } from "lucide-react";

export function AppLayout({ children }: { children: React.ReactNode }) {
  const [location] = useLocation();

  const menuItems = [
    { title: "Dashboard", icon: Activity, url: "/" },
    { title: "Patients", icon: Users, url: "/patients" },
    { title: "Doctors", icon: UserRound, url: "/doctors" },
    { title: "Appointments", icon: Calendar, url: "/appointments" },
    { title: "Bills", icon: CreditCard, url: "/bills" },
    { title: "AI Checker", icon: Stethoscope, url: "/ai-checker" },
  ];

  return (
    <SidebarProvider>
      <div className="min-h-screen flex w-full">
        <Sidebar>
          <SidebarHeader className="p-4">
            <h2 className="text-xl font-bold tracking-tight flex items-center gap-2">
              <Activity className="h-6 w-6 text-primary" />
              <span>SmartCare</span>
            </h2>
          </SidebarHeader>
          <SidebarContent>
            <SidebarMenu>
              {menuItems.map((item) => (
                <SidebarMenuItem key={item.url}>
                  <SidebarMenuButton asChild isActive={location === item.url || (item.url !== "/" && location.startsWith(item.url))}>
                    <Link href={item.url} className="flex items-center gap-2">
                      <item.icon className="h-4 w-4" />
                      <span>{item.title}</span>
                    </Link>
                  </SidebarMenuButton>
                </SidebarMenuItem>
              ))}
            </SidebarMenu>
          </SidebarContent>
          <SidebarFooter className="p-4 text-xs text-sidebar-foreground/60">
            Smart Hospital OS v1.0
          </SidebarFooter>
        </Sidebar>
        <main className="flex-1 flex flex-col min-w-0 bg-background overflow-auto">
          <header className="h-14 border-b flex items-center px-4 shrink-0 bg-card">
            <SidebarTrigger />
          </header>
          <div className="flex-1 p-6 md:p-8 max-w-7xl mx-auto w-full">
            {children}
          </div>
        </main>
      </div>
    </SidebarProvider>
  );
}
