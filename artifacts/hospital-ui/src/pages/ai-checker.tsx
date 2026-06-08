import React, { useState } from "react";
import { useCheckSymptoms } from "@workspace/api-client-react";
import { Card, CardContent, CardHeader, CardTitle, CardDescription, CardFooter } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Stethoscope, Sparkles, Activity, UserRound, ArrowRight } from "lucide-react";
import { StatusBadge } from "@/components/status-badge";
import { Progress } from "@/components/ui/progress";

const COMMON_SYMPTOMS = [
  "fever", "headache", "chest pain", "nausea", "fatigue", 
  "shortness of breath", "cough", "dizziness", "joint pain", 
  "vomiting", "sore throat", "abdominal pain", "chills"
];

export default function AiChecker() {
  const [selectedSymptoms, setSelectedSymptoms] = useState<string[]>([]);
  
  const checkMutation = useCheckSymptoms();

  const toggleSymptom = (symptom: string) => {
    setSelectedSymptoms(prev => 
      prev.includes(symptom) 
        ? prev.filter(s => s !== symptom)
        : [...prev, symptom]
    );
  };

  const handleAnalyze = () => {
    if (selectedSymptoms.length === 0) return;
    checkMutation.mutate({ data: { symptoms: selectedSymptoms } });
  };

  const result = checkMutation.data;

  return (
    <div className="space-y-6 max-w-5xl mx-auto">
      <div className="text-center mb-8">
        <div className="inline-flex items-center justify-center p-3 bg-primary/10 rounded-full mb-4">
          <Stethoscope className="h-8 w-8 text-primary" />
        </div>
        <h1 className="text-3xl font-bold tracking-tight">AI Symptom Checker</h1>
        <p className="text-muted-foreground mt-2 max-w-2xl mx-auto">
          Select reported symptoms to receive instant AI-powered preliminary analysis, urgency classification, and recommended specialist routing.
        </p>
      </div>

      <div className="grid gap-8 md:grid-cols-2">
        <Card className="shadow-md border-primary/20">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Activity className="h-5 w-5 text-primary" />
              Reported Symptoms
            </CardTitle>
            <CardDescription>Select all symptoms that apply to the patient.</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="flex flex-wrap gap-2">
              {COMMON_SYMPTOMS.map(symptom => {
                const isSelected = selectedSymptoms.includes(symptom);
                return (
                  <Badge 
                    key={symptom}
                    variant={isSelected ? "default" : "outline"}
                    className={`cursor-pointer text-sm py-1.5 px-3 transition-all ${isSelected ? 'bg-primary hover:bg-primary/90' : 'hover:bg-muted'}`}
                    onClick={() => toggleSymptom(symptom)}
                  >
                    {symptom}
                  </Badge>
                );
              })}
            </div>
            
            {selectedSymptoms.length > 0 && (
              <div className="mt-6 pt-4 border-t">
                <p className="text-sm font-medium mb-2">Selected ({selectedSymptoms.length}):</p>
                <div className="flex flex-wrap gap-1.5">
                  {selectedSymptoms.map(s => (
                    <span key={s} className="text-xs bg-muted px-2 py-1 rounded-md text-muted-foreground">
                      {s}
                    </span>
                  ))}
                </div>
              </div>
            )}
          </CardContent>
          <CardFooter className="bg-muted/30 border-t p-4">
            <Button 
              className="w-full h-12 text-base" 
              onClick={handleAnalyze}
              disabled={selectedSymptoms.length === 0 || checkMutation.isPending}
            >
              {checkMutation.isPending ? (
                "Analyzing..."
              ) : (
                <>
                  <Sparkles className="h-4 w-4 mr-2" />
                  Analyze Symptoms
                </>
              )}
            </Button>
          </CardFooter>
        </Card>

        <div>
          {result ? (
            <Card className="h-full border-primary/30 shadow-lg relative overflow-hidden animate-in fade-in slide-in-from-bottom-4 duration-500">
              <div className="absolute top-0 inset-x-0 h-1 bg-gradient-to-r from-primary/40 via-primary to-primary/40" />
              <CardHeader className="pb-4">
                <div className="flex justify-between items-start mb-2">
                  <Badge variant="outline" className="bg-primary/5 text-primary border-primary/20">
                    AI Assessment Complete
                  </Badge>
                  <StatusBadge status={result.urgencyLevel} type="urgency" />
                </div>
                <CardTitle className="text-2xl mt-2">Analysis Results</CardTitle>
              </CardHeader>
              <CardContent className="space-y-6">
                
                {result.confidenceScore !== undefined && (
                  <div className="space-y-1.5">
                    <div className="flex justify-between text-sm">
                      <span className="text-muted-foreground font-medium">Confidence Score</span>
                      <span className="font-bold">{Math.round(result.confidenceScore * 100)}%</span>
                    </div>
                    <Progress value={result.confidenceScore * 100} className="h-2" />
                  </div>
                )}

                <div>
                  <h4 className="text-sm font-semibold text-muted-foreground uppercase tracking-wider mb-2">Possible Conditions</h4>
                  <ul className="space-y-2">
                    {result.possibleDiseases.map((disease, i) => (
                      <li key={i} className="flex items-start gap-2 bg-muted/40 p-2 rounded-md">
                        <ArrowRight className="h-4 w-4 text-primary mt-0.5 shrink-0" />
                        <span className="font-medium">{disease}</span>
                      </li>
                    ))}
                  </ul>
                </div>

                <div className="grid gap-4 sm:grid-cols-2">
                  <div className="bg-blue-50 dark:bg-blue-900/20 p-4 rounded-lg border border-blue-100 dark:border-blue-900/30">
                    <h4 className="text-xs font-semibold text-blue-800 dark:text-blue-300 uppercase tracking-wider mb-1 flex items-center gap-1.5">
                      <UserRound className="h-3.5 w-3.5" /> Recommended Specialist
                    </h4>
                    <p className="font-bold text-blue-900 dark:text-blue-100 text-lg">{result.recommendedSpecialist}</p>
                  </div>
                </div>

                <div>
                  <h4 className="text-sm font-semibold text-muted-foreground uppercase tracking-wider mb-2">Clinical Advice</h4>
                  <p className="text-sm leading-relaxed p-3 bg-muted/50 rounded-md border-l-2 border-primary">
                    {result.advice}
                  </p>
                </div>
              </CardContent>
            </Card>
          ) : (
            <div className="h-full flex flex-col items-center justify-center p-8 text-center border-2 border-dashed rounded-xl bg-muted/10 text-muted-foreground">
              <Sparkles className="h-12 w-12 mb-4 opacity-20" />
              <p className="text-lg font-medium">Awaiting Input</p>
              <p className="text-sm max-w-[250px] mt-2">
                Select symptoms and click analyze to generate an AI assessment.
              </p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
