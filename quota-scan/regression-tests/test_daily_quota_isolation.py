import pathlib, subprocess, sys, tempfile
source=pathlib.Path(sys.argv[1]).read_text()
method=source[source.index("private static List<ProjectQuota> getPerDayQuota"):source.index("private static HashMap<String, Integer> buildIndexMap")]
loop=method.index("      for (TimeSeriesData data : response.iterateAll())")
before=method[method.index("    List<ProjectQuota> projectQuotas"):method.index("    try (QueryServiceClient")]
body=method[loop:method.index("    } catch (IOException")]
program="""import java.util.*;
import java.time.*;
import java.util.logging.*;
class Regression {
 static final Logger logger=Logger.getLogger("test");
 static final LocalDate today=LocalDate.of(2026,12,11);
 static final long end=ZonedDateTime.of(today,LocalTime.MAX,ZoneId.of("UTC")).toEpochSecond();
 record Time(long seconds){ public long getSeconds(){return seconds;} public Time getEndTime(){return this;} }
 record Value(long n){public long getInt64Value(){return n;} public String getStringValue(){return "metric";}}
 record PointData(long time,long value){public Time getTimeInterval(){return new Time(time);} public Value getValues(int i){return new Value(value);} }
 record TimeSeriesData(List<PointData> pts){public List<PointData> getPointDataList(){return pts;} public Value getLabelValues(int i){return new Value(0);} }
 record Response(List<TimeSeriesData> data){public List<TimeSeriesData> iterateAll(){return data;} }
 record ProjectQuota(long current,long max){}
 enum Quotas{ RATE }
 static ProjectQuota populateProjectQuota(TimeSeriesData d, HashMap<String,Long> values,Object ts,HashMap<String,Integer> indexMap,Quotas q){return new ProjectQuota(values.get("current"),values.get("max"));}
 static List<ProjectQuota> aggregate(Response response){
 HashMap<String,Integer> indexMap=new HashMap<>(); indexMap.put("metric.quota_metric",0); Object ts=null;
"""+before+body+"""
 return projectQuotas;
 }
 public static void main(String[] args){
 logger.setLevel(Level.OFF);
 var a=new TimeSeriesData(List.of(new PointData(end,80), new PointData(end-86400,100)));
 var b=new TimeSeriesData(List.of(new PointData(end,5),new PointData(end-86400,8)));
 var c=new TimeSeriesData(List.of(new PointData(end-86400,2)));
 var expected=List.of(new ProjectQuota(80,100),new ProjectQuota(5,8),new ProjectQuota(0,2));
 var actual=aggregate(new Response(List.of(a,b,c)));
 if(!actual.equals(expected))throw new AssertionError("expected "+expected+" got "+actual);
 System.out.println("PASS: current and max isolated across 3 quota metrics, including missing current");
 }
}
"""
with tempfile.TemporaryDirectory() as tmp:
 p=pathlib.Path(tmp)/"Regression.java";p.write_text(program)
 subprocess.run(["java",str(p)],check=True)
