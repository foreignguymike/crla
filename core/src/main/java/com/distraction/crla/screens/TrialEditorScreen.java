package com.distraction.crla.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.*;
import com.distraction.crla.entry.TrialData;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** Developer-only trial editor. Open with context.sm.push(new TrialEditorScreen(context));
 * All editing is on a private draft; never writes campaign progress. */
public final class TrialEditorScreen extends Screen {
    private static final int MAX_ARMS = 4, MAX_NODES = 64;
    private static final float GRID = 50f;
    private static final Rectangle FIELD = new Rectangle(408, 290, 810, 704);
    private static final float QX = 492, QW = 71, QY = 168, QH = 35;
    private static final Color[] NODE_COLORS = {Constants.POSITIVE, Constants.NEGATIVE,
        Constants.RESONANCE, Constants.RESONANCE, Constants.RESONANCE, Constants.DANGER, Constants.ACCEPT};
    private final BitmapFont font, small, heading;
    private final Json json = new Json();
    private final Random random = new Random();
    private final Rectangle scissors = new Rectangle();
    private final InputProcessor previousProcessor;
    private final List<Hit> hits = new ArrayList<>();
    private final List<Arm> arms = new ArrayList<>();
    private final List<Node> nodes = new ArrayList<>();
    private TrialData data;
    private LMA lma;
    private Instruction[][] queue;
    private TrialAnalyzer analyzer;
    private int selectedNode = -1, depthLimit = 5, selectedDepth = 1;
    private boolean totalCostHistogram;
    private boolean snap = true, includeIdle, dragNode, dragChanged, pan, scrub, dialogOpen, hideExamples = true;
    private float mx, my, lastX, lastY, dragStartX, dragStartY, dragOffsetX, dragOffsetY, centerX, centerY, zoom = 1.5f;
    private NodeType placeType;
    private String message = "Create a trial, or load an existing ID.";

    private static final class Hit {
        final Rectangle bounds;
        final Runnable run;
        Hit(float x, float y, float w, float h, Runnable run) {
            bounds = new Rectangle(x,y,w,h); this.run = run;
        }
    }
    private interface TextAction { void apply(String text); }

    public TrialEditorScreen(Context context) { this(context, null); }
    /** Pass an already initialized TrialData from Context/ProgressionManager to edit a copy. */
    public TrialEditorScreen(Context context, TrialData source) {
        super(context);
        font = context.getUIFont(); small = context.getLabelFont(); heading = context.getUiValueFont();
        json.setOutputType(JsonWriter.OutputType.json);
        json.setUsePrototypes(false);
        previousProcessor = Gdx.input.getInputProcessor();
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean scrolled(float amountX, float amountY) {
                if (dialogOpen) return false;
                mouse();
                if (!FIELD.contains(mx,my)) return false;
                float wx = worldX(mx), wy = worldY(my);
                zoom = MathUtils.clamp(zoom * (float)Math.pow(1.15, amountY), .25f, 12f);
                centerX = wx - (mx - FIELD.x - FIELD.width/2) * zoom;
                centerY = wy - (my - FIELD.y - FIELD.height/2) * zoom;
                camera(); return true;
            }
        });
        if (source == null) newDraft(); else load(source, true);
    }

    private void newDraft() {
        TrialData d = new TrialData();
        d.id = "new_trial"; d.briefing = ""; d.version = LMAType.V2;
        d.minCharge = -3; d.maxCharge = 3; d.requiredResonance = 0;
        d.allowedInstructions = Instruction.values();
        d.targetCycles = 3; d.targetInstructions = 3; d.targetCost = 10;
        d.arms = new TrialData.ArmData[]{armData(ArmType.ARM300, 0), armData(ArmType.ARM200, 90)};
        TrialData.NodeData exit = new TrialData.NodeData(); exit.type = NodeType.EXIT; exit.x = -400; exit.y = 0;
        d.nodes = new TrialData.NodeData[]{exit};
        load(d, true);
        message = "New draft. Select a node type, then click the field.";
    }

    private static TrialData.ArmData armData(ArmType type, int deg) {
        TrialData.ArmData a = new TrialData.ArmData(); a.type = type; a.deg = deg; return a;
    }

    private void load(TrialData source, boolean initialized) {
        // Explicit copy via the same serialization as trial files. Never edit source.
        TrialData d = json.fromJson(TrialData.class, json.toJson(source));
        if (d == null || d.arms == null || d.arms.length < 1 || d.arms.length > MAX_ARMS)
            throw new IllegalArgumentException("Trial requires 1-4 arms");
        if (d.nodes == null) d.nodes = new TrialData.NodeData[0];
        if (d.nodes.length > MAX_NODES) throw new IllegalArgumentException("64 nodes max");
        for (TrialData.ArmData a : d.arms) if (a == null || a.type == null) throw new IllegalArgumentException("Missing arm type");
        for (TrialData.NodeData n : d.nodes) {
            if (n == null || n.type == null || !finite(n.x) || !finite(n.y)) throw new IllegalArgumentException("Invalid node");
        }
        if (d.version == null) d.version = LMAType.V1;
        if (d.minCharge < -3 || d.maxCharge > 3 || d.minCharge > d.maxCharge || d.requiredResonance < 0 || d.requiredResonance > 3)
            throw new IllegalArgumentException("Invalid extraction requirements");
        if (!initialized && d.initialDeg != 0) {
            d.arms[0].deg += d.initialDeg;
            float cos = MathUtils.cosDeg(d.initialDeg), sin = MathUtils.sinDeg(d.initialDeg);
            for (TrialData.NodeData n : d.nodes) {
                float x = n.x, y = n.y; n.x = x*cos-y*sin; n.y = x*sin+y*cos;
            }
        }
        // Context already applied initialDeg to loaded trials. Export baked coordinates.
        d.initialDeg = 0;
        TrialData.Benchmarks importedBenchmarks = d.benchmarks;
        data = d; selectedNode = -1; placeType = null; dragNode = false;
        invalidate(); data.benchmarks = importedBenchmarks; rebuild(true); fit();
    }

    private static boolean finite(float x) { return !Float.isNaN(x) && !Float.isInfinite(x) && Math.abs(x)<=100000f; }
    private void invalidate() {
        if (analyzer != null) analyzer.cancel();
        analyzer = null;
        if (data != null) data.benchmarks = null;
    }
    private void changed(boolean clearQueue) { invalidate(); rebuild(clearQueue); message = "Draft changed. Calculate to refresh analysis."; }
    private void rebuild(boolean clearQueue) {
        arms.clear(); nodes.clear();
        for (int i = 0; i < data.arms.length; i++) {
            TrialData.ArmData a = data.arms[i]; arms.add(new Arm(context,a.type,Constants.ARM_COLORS[i],a.deg));
        }
        for (TrialData.NodeData n : data.nodes) nodes.add(new Node(context,n.type,n.x,n.y));
        if (clearQueue || queue == null || queue.length != arms.size()) {
            queue = new Instruction[arms.size()][LMA.MAX_CYCLES];
            for (Instruction[] row : queue) Arrays.fill(row, Instruction.IDLE);
        }
        lma = new LMA(context,arms,nodes,data); lma.calculate(queue);
    }
    private void camera() {
        centerX=MathUtils.clamp(centerX,-100000f,100000f);
        centerY=MathUtils.clamp(centerY,-100000f,100000f);
        cam.zoom = zoom;
        cam.position.set(centerX - (FIELD.x + FIELD.width/2 - Constants.WIDTH/2f)*zoom,
            centerY - (FIELD.y + FIELD.height/2 - Constants.HEIGHT/2f)*zoom, 0);
        cam.update();
    }
    private void fit() {
        float r = lma.getReach()+90;
        float minX=-r, maxX=r, minY=-r, maxY=r;
        for (Node n : nodes) {
            minX=Math.min(minX,n.x-n.w/2-50); maxX=Math.max(maxX,n.x+n.w/2+50);
            minY=Math.min(minY,n.y-n.h/2-50); maxY=Math.max(maxY,n.y+n.h/2+50);
        }
        centerX=(minX+maxX)/2; centerY=(minY+maxY)/2;
        zoom=MathUtils.clamp(Math.max((maxX-minX)/FIELD.width,(maxY-minY)/FIELD.height),.25f,12f);
        camera();
    }
    private float worldX(float x) { return centerX + (x-FIELD.x-FIELD.width/2)*zoom; }
    private float worldY(float y) { return centerY + (y-FIELD.y-FIELD.height/2)*zoom; }
    private float snapped(float v) { v=MathUtils.clamp(v,-100000f,100000f); return snap ? Math.round(v/GRID)*GRID : v; }
    private void mouse() {
        m.set(Gdx.input.getX(),Gdx.input.getY(),0); uiCam.unproject(m); mx=m.x; my=m.y;
    }
    @Override public void resize(int width,int height) {
        super.resize(width,height); uiViewport.update(width,height,true); camera();
    }
    private void close() {
        invalidate(); Gdx.input.setInputProcessor(previousProcessor); context.sm.pop();
    }
    @Override public void input() {
        if (dialogOpen) return;
        mouse();
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) { if (placeType!=null) placeType=null; else close(); return; }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DEL) || Gdx.input.isKeyJustPressed(Input.Keys.FORWARD_DEL)) deleteNode();
        boolean left=Gdx.input.isButtonPressed(Input.Buttons.LEFT);
        boolean right=Gdx.input.isButtonPressed(Input.Buttons.RIGHT) || Gdx.input.isButtonPressed(Input.Buttons.MIDDLE);
        if (!left) {
            if (dragNode) { dragNode=false; if(dragChanged) message="Node moved. Calculate to refresh analysis."; }
            scrub=false;
        }
        if (!right) pan=false;
        if (right && !pan && !dragNode && !scrub && FIELD.contains(mx,my)) { pan=true; lastX=mx; lastY=my; }
        if (pan) { centerX-=(mx-lastX)*zoom; centerY-=(my-lastY)*zoom; lastX=mx; lastY=my; camera(); return; }
        if (dragNode && left && selectedNode>=0) {
            // A plain click only selects; do not snap or invalidate analysis until moved.
            if (!dragChanged && Math.abs(mx-dragStartX)+Math.abs(my-dragStartY)<3f) return;
            TrialData.NodeData n=data.nodes[selectedNode];
            float x=snapped(worldX(mx)+dragOffsetX), y=snapped(worldY(my)+dragOffsetY);
            if(n.x!=x || n.y!=y){
                if(!dragChanged){invalidate();lma.jumpTo(0);dragChanged=true;}
                n.x=x;n.y=y;nodes.get(selectedNode).x=x;nodes.get(selectedNode).y=y;
                lma.calculate(queue);
            }
            return;
        }
        if (scrub && left) { seek(); return; }
        if (!Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) return;
        for (int i=hits.size()-1;i>=0;i--) {
            Hit hit=hits.get(i);
            if (hit.bounds.contains(mx,my)) { hit.run.run(); return; }
        }
        if (FIELD.contains(mx,my)) {
            float x=worldX(mx), y=worldY(my);
            if (placeType!=null) { addNode(placeType,snapped(x),snapped(y)); placeType=null; return; }
            selectedNode=-1;
            for (int i=nodes.size()-1;i>=0;i--) {
                if (nodes.get(i).contains(x,y)) { selectedNode=i; break; }
            }
            if (selectedNode>=0) {
                lma.pause(); dragNode=true; dragChanged=false;
                dragStartX=mx;dragStartY=my;
                dragOffsetX=nodes.get(selectedNode).x-x;dragOffsetY=nodes.get(selectedNode).y-y;
            }
        }
    }
    @Override public void update(float dt) {
        lma.update(dt);
        if (analyzer!=null && analyzer.isRunning()) analyzer.advance(5_000_000L);
    }

    /** Generate a private draft layout, without running the solver. */
    private void randomize(boolean randomMix) {
        List<NodeType> types = new ArrayList<>();
        int minCharge = data.minCharge, maxCharge = data.maxCharge;
        int resonance = data.requiredResonance;
        int armCount = data.arms.length;
        if (randomMix) {
            // Keep the apparatus size/version, but generate a new puzzle recipe.
            minCharge = -3; maxCharge = 3;
            int chargeMode = random.nextInt(4);
            if (chargeMode == 1 || chargeMode == 3) {
                minCharge = 1 + random.nextInt(2);
                for (int i = 0, n = 1 + random.nextInt(2); i < n; i++) types.add(NodeType.POSITIVE);
                if (chargeMode == 3) types.add(NodeType.NEGATIVE);
            } else if (chargeMode == 2) {
                maxCharge = -1 - random.nextInt(2);
                for (int i = 0, n = 1 + random.nextInt(2); i < n; i++) types.add(NodeType.NEGATIVE);
                if (random.nextBoolean()) types.add(NodeType.POSITIVE);
            }
            // Occasionally require an exact charge rather than a range.
            if (chargeMode != 0 && random.nextInt(3) == 0) {
                if (minCharge > 0) maxCharge = minCharge;
                else minCharge = maxCharge;
            }
            resonance = random.nextInt(Math.min(3, armCount) + 1);
            NodeType[] resTypes = {NodeType.RES1, NodeType.RES2, NodeType.RES3};
            for (int i = 0; i < resonance; i++) types.add(resTypes[i]);
            for (int i = 0, n = random.nextInt(armCount == 1 ? 2 : 3); i < n; i++) types.add(NodeType.DANGER);
            // Avoid a completely empty objective in Random Mix.
            if (types.isEmpty()) { types.add(NodeType.POSITIVE); minCharge = 1; }
            types.add(NodeType.EXIT);
        } else {
            boolean hasExit = false;
            for (TrialData.NodeData node : data.nodes) {
                types.add(node.type);
                hasExit |= node.type == NodeType.EXIT;
            }
            if (!hasExit) {
                if (types.size() >= MAX_NODES) { message = "Randomize needs room for an EXIT."; return; }
                types.add(NodeType.EXIT);
            }
        }

        float[] radii = new float[types.size()];
        for (int i = 0; i < radii.length; i++)
            radii[i] = new Node(context, types.get(i), 0, 0).w / 2f;
        float crystalRadius = new Crystal(context).w / 2f;
        int maxActive = data.version.simul < 0 ? armCount : Math.min(armCount, data.version.simul);
        ArmType[] armTypes = ArmType.values();

        // Bounded retries: dense templates may not fit. Never partially replace a draft.
        for (int attempt = 0; attempt < 12; attempt++) {
            TrialData.ArmData[] newArms = new TrialData.ArmData[armCount];
            float[] lengths = new float[armCount];
            for (int i = 0; i < armCount; i++) {
                ArmType type = armTypes[random.nextInt(armTypes.length)];
                int deg = 45 * random.nextInt(8);
                newArms[i] = armData(type, deg);
                lengths[i] = new Arm(context, type, Constants.ARM_COLORS[i], deg).getReach();
            }
            TrialData.NodeData[] newNodes = randomNodes(newArms, lengths, types, radii,
                crystalRadius, maxActive, snap, random);
            if (newNodes == null) continue;

            data.arms = newArms;
            data.nodes = newNodes;
            data.minCharge = minCharge;
            data.maxCharge = maxCharge;
            data.requiredResonance = resonance;
            selectedNode = -1; placeType = null;
            dragNode = dragChanged = pan = scrub = false;
            changed(true); // Cancels analysis, clears benchmarks and resets preview queue.
            fit();
            message = (randomMix ? "Random mix" : "Random layout") +
                " generated. Calculate to check solvability and update targets.";
            return;
        }
        message = "Could not fit all nodes. Try fewer nodes, more arms or Snap off. Draft unchanged.";
    }

    /** Sample plausible crystal positions, not successful programs. The current
     * apparatus uses +/-90 degree instructions and synchronized linear rotation. */
    private static TrialData.NodeData[] randomNodes(TrialData.ArmData[] arms, float[] lengths,
            List<NodeType> types, float[] radii, float crystalRadius, int maxActive,
            boolean snap, Random random) {
        float startX = 0, startY = 0, deg = 0;
        for (int i = 0; i < arms.length; i++) {
            deg += arms[i].deg;
            startX += MathUtils.cosDeg(deg) * lengths[i];
            startY += MathUtils.sinDeg(deg) * lengths[i];
        }
        TrialData.NodeData[] result = new TrialData.NodeData[types.size()];
        for (int i = 0; i < result.length; i++) {
            for (int attempt = 0; attempt < 400; attempt++) {
                // A random boundary configuration followed by one legal cycle.
                // Ignore all nodes when sampling; the layout need not be solvable.
                int mask;
                do { mask = random.nextInt(1 << arms.length); }
                while (Integer.bitCount(mask) > maxActive);
                float t = (float)random.nextInt(LMA.SAMPLES_PER_CYCLE + 1) / LMA.SAMPLES_PER_CYCLE;
                float x = 0, y = 0;
                deg = 0;
                for (int a = 0; a < arms.length; a++) {
                    int angle = arms[a].deg + 90 * random.nextInt(4);
                    int delta = (mask & (1 << a)) == 0 ? 0 : (random.nextBoolean() ? 90 : -90);
                    deg += angle + delta * t;
                    x += MathUtils.cosDeg(deg) * lengths[a];
                    y += MathUtils.sinDeg(deg) * lengths[a];
                }
                if (snap) { x = Math.round(x / GRID) * GRID; y = Math.round(y / GRID) * GRID; }

                // Keep nodes away from the initial crystal, base, and each other.
                if (tooClose(x, y, startX, startY, radii[i] + crystalRadius + 20f)) continue;
                if (tooClose(x, y, 0, 0, radii[i] + 55f)) continue;
                boolean crowded = false;
                for (int j = 0; j < i; j++) {
                    if (tooClose(x, y, result[j].x, result[j].y, radii[i] + radii[j] + 20f)) {
                        crowded = true; break;
                    }
                }
                if (crowded) continue;
                TrialData.NodeData node = new TrialData.NodeData();
                node.type = types.get(i); node.x = x; node.y = y;
                result[i] = node;
                break;
            }
            if (result[i] == null) return null;
        }
        return result;
    }

    private static boolean tooClose(float x, float y, float ox, float oy, float distance) {
        float dx = x - ox, dy = y - oy;
        return dx * dx + dy * dy < distance * distance;
    }

    private void addNode(NodeType type,float x,float y) {
        if (data.nodes.length>=MAX_NODES) { message="64 nodes maximum."; return; }
        TrialData.NodeData n=new TrialData.NodeData(); n.type=type; n.x=x; n.y=y;
        data.nodes=Arrays.copyOf(data.nodes,data.nodes.length+1); data.nodes[data.nodes.length-1]=n;
        selectedNode=data.nodes.length-1; changed(false);
    }
    private void deleteNode() {
        if (selectedNode<0 || selectedNode>=data.nodes.length) return;
        dragNode=false;
        TrialData.NodeData[] copy=new TrialData.NodeData[data.nodes.length-1];
        System.arraycopy(data.nodes,0,copy,0,selectedNode);
        System.arraycopy(data.nodes,selectedNode+1,copy,selectedNode,copy.length-selectedNode);
        data.nodes=copy; selectedNode=Math.min(selectedNode,copy.length-1); changed(false);
    }
    private void moveNodeOrder(int delta) {
        int to=selectedNode+delta;
        if (selectedNode<0 || to<0 || to>=data.nodes.length) return;
        TrialData.NodeData n=data.nodes[selectedNode]; data.nodes[selectedNode]=data.nodes[to]; data.nodes[to]=n;
        selectedNode=to; changed(false);
    }
    private void armCount(int delta) {
        int count=data.arms.length+delta; if(count<1 || count>MAX_ARMS)return;
        data.arms=Arrays.copyOf(data.arms,count);
        if(delta>0)data.arms[count-1]=armData(ArmType.ARM200,90);
        changed(true);fit();
    }
    private void moveArm(int index,int delta) {
        int to=index+delta;if(to<0||to>=data.arms.length)return;
        TrialData.ArmData a=data.arms[index]; data.arms[index]=data.arms[to];data.arms[to]=a;changed(true);
    }
    private void editCell(int arm,int col) {
        Instruction next=Instruction.values()[(queue[arm][col].ordinal()+1)%Instruction.values().length];
        int active=0; for(int a=0;a<queue.length;a++)if(a!=arm&&queue[a][col]!=Instruction.IDLE)active++;
        if(next!=Instruction.IDLE&&data.version.simul>=0&&active>=data.version.simul){ message="Cycle at actuator limit.";return; }
        queue[arm][col]=next;lma.jumpTo(0);lma.calculate(queue);
    }
    private void clearQueue() { for(Instruction[] row:queue)Arrays.fill(row,Instruction.IDLE);lma.jumpTo(0);lma.calculate(queue); }
    private void seek() { lma.jumpTo(MathUtils.clamp((mx-QX)/(QW*10),0,1)*lma.getEndTime()); }
    private void calculate() {
        if(analyzer!=null&&analyzer.isRunning()){analyzer.cancel();return;}
        boolean exit=false;for(TrialData.NodeData n:data.nodes)exit|=n.type==NodeType.EXIT;
        if(!exit){message="Add at least one EXIT before calculating.";return;}
        // Private list snapshot. The editor cancels the analysis before any geometry edits.
        analyzer=new TrialAnalyzer(data,new ArrayList<>(arms),new ArrayList<>(nodes),new Crystal(context).w/2f,depthLimit,includeIdle);
        selectedDepth=Math.min(Math.max(0,selectedDepth),depthLimit);message="Counting first-success instruction queues.";
    }
    private void useTargets() {
        if(analyzer==null)return;
        int cycles=-1, cost=Integer.MAX_VALUE, ins=Integer.MAX_VALUE;
        for(int d=0;d<=analyzer.getCompletedDepth();d++){
            TrialAnalyzer.Row row=analyzer.getRow(d);
            if(row!=null&&row.minCost>=0){if(cycles<0)cycles=d;cost=Math.min(cost,row.minCost);ins=Math.min(ins,row.minInstructions);}
        }
        if(cycles<0){message="No solution in completed depths.";return;}
        data.targetCycles=cycles;data.targetInstructions=ins;data.targetCost=cost;
        message="Targets set to independent bests in completed depths.";
    }
    private void loadExample() {
        if(analyzer==null||hideExamples)return;
        Instruction[][] example=analyzer.cheapestQueue(selectedDepth);
        if(example==null){message="No completed solution for selected depth.";return;}
        queue=example;lma.jumpTo(0);lma.calculate(queue);
        message=lma.hasSolution()?"Cheapest example loaded and verified by gameplay solver.":"WARNING: example did not replay successfully.";
    }
    private void prompt(String title,String value,TextAction action) {
        if(dialogOpen)return;
        dialogOpen=true;
        javax.swing.SwingUtilities.invokeLater(()->{
            String result=null;
            String error=null;
            try {
                result=javax.swing.JOptionPane.showInputDialog(null,title,value==null?"":value);
            }catch(Exception ex){error=ex.getMessage();}
            final String input=result, failure=error;
            Gdx.app.postRunnable(()->{
                dialogOpen=false;
                if(failure!=null){message="Text input unavailable: "+failure;return;}
                if(input==null)return;
                try{action.apply(input);}catch(Exception ex){message="Error: "+ex.getMessage();}
            });
        });
    }
    private void promptInt(String title,int value,int low,int high,TextAction action) {
        prompt(title,String.valueOf(value),s->{int v=Integer.parseInt(s.trim());if(v<low||v>high)throw new IllegalArgumentException("Expected "+low+" to "+high);action.apply(String.valueOf(v));});
    }
    /** Export raw aggregated histograms from fully searched rows, with square-root display compression. */
    private String exportJson() {
        if (analyzer != null) data.benchmarks = buildBenchmarks();
        return json.prettyPrint(data);
    }

    private TrialData.Benchmarks buildBenchmarks() {
        int last = analyzer.getCompletedDepth(), first = -1;
        for (int d = 0; d <= last; d++) {
            if (analyzer.getRow(d).total.signum() > 0) { first = d; break; }
        }
        if (first < 0) return null;
        double[] cycles = new double[last + 1];
        double[] instructions = new double[last * arms.size() + 1];
        double[] cost = new double[analyzer.getRow(last).costs.length];
        for (int d = first; d <= last; d++) {
            TrialAnalyzer.Row row = analyzer.getRow(d);
            cycles[d] = row.total.doubleValue();
            for (int i = 0; i < row.instructionCounts.length; i++)
                if (row.instructionCounts[i] != null)
                    instructions[i] += row.instructionCounts[i].doubleValue();
            for (int i = 0; i < row.costs.length; i++)
                cost[i] += row.atCost(i).doubleValue();
        }
        TrialData.Benchmarks b = new TrialData.Benchmarks();
        b.searchedThrough = last; b.includeIdle = includeIdle;
        b.cycles = benchmarkHistogram(cycles);
        b.instructions = benchmarkHistogram(instructions);
        b.cost = benchmarkHistogram(cost);
        return b;
    }

    private TrialData.Histogram benchmarkHistogram(double[] weights) {
        int first = 0, last = weights.length - 1;
        while (first < last && weights[first] == 0) first++;
        while (last > first && weights[last] == 0) last--;
        double peak = 0;
        for (double w : weights) peak = Math.max(peak, w);
        TrialData.Histogram h = new TrialData.Histogram();
        h.min = first; h.counts = new int[last - first + 1];
        for (int i = first; i <= last; i++)
            if (weights[i] > 0) h.counts[i - first] = Math.max(1, (int)Math.round(1000 * Math.sqrt(weights[i] / peak)));
        return h;
    }

    private void copyJson() {
        try{Gdx.app.getClipboard().setContents(exportJson());message="Trial JSON copied. Paste object into trials.json.";}
        catch(Exception ex){message="Clipboard unavailable: "+ex.getMessage();}
    }
    private void pasteJson() {
        try{String text=Gdx.app.getClipboard().getContents();if(text==null||text.trim().isEmpty())throw new IllegalArgumentException("Clipboard is empty");load(json.fromJson(TrialData.class,text),false);message="Imported trial JSON.";}
        catch(Exception ex){message="Import failed: "+ex.getMessage();}
    }
    private void loadId() {
        prompt("Existing trial ID",data.id==null?"":data.id,id->{TrialData d=context.getManager().getTrialData(id.trim());if(d==null)throw new IllegalArgumentException("Unknown trial ID");load(d,true);message="Loaded private copy of "+id;});
    }
    private void saveFile() {
        try{
            String path=draftPath(data.id);Gdx.files.local(path).writeString(exportJson(),false,"UTF-8");message="Saved local "+path;
        }catch(Exception ex){message="File save failed: "+ex.getMessage()+"; use Copy JSON.";}
    }

    private String draftPath(String id) {
        String safe=id==null?"new_trial":id.replaceAll("[^A-Za-z0-9_-]","_");
        return "editor/"+(safe.isEmpty()?"new_trial":safe)+".json";
    }
    private void openFile() {
        prompt("Saved draft ID",data.id,id->{
            String path=draftPath(id.trim());
            String text=Gdx.files.local(path).readString("UTF-8");
            load(json.fromJson(TrialData.class,text),false);message="Opened local "+path;
        });
    }

    @Override public void render() {
        hits.clear();sb.begin();sb.setProjectionMatrix(uiCam.combined);
        rect(0,0,Constants.WIDTH,Constants.HEIGHT,Constants.UI1);
        rect(12,1008,1896,60,Constants.UI2);
        text(heading,"TRIAL EDITOR",28,1051,Constants.UI6);
        text(small,shorten(data.id,26),252,1048,Constants.UI5);
        button(600,1018,115,40,"New",()->newDraft());
        button(725,1018,120,40,"Load ID",()->loadId());
        button(855,1018,145,40,"Paste JSON",()->pasteJson());
        button(1010,1018,145,40,"Copy JSON",()->copyJson());
        button(1165,1018,145,40,"Save JSON",()->saveFile());
        button(1320,1018,150,40,"Open draft",()->openFile());
        button(1780,1018,112,40,"Exit",()->close());
        button(1480,1018,140,40,"Randomize",()->randomize(false));
        button(1630,1018,140,40,"Random Mix",()->randomize(true));
        panel(12,62,382,932);panel(1232,62,676,932);
        renderSettings();renderField();renderQueue();renderAnalysis();
        rect(12,12,1896,38,Constants.UI2);text(small,shorten(message,170),24,39,Constants.UI55);
        sb.setColor(Color.WHITE);sb.end();
    }
    private void renderSettings() {
        text(heading,"Trial configuration",26,977,Constants.UI6);
        button(26,918,170,36,"ID: "+shorten(data.id,13),()->prompt("Trial ID",data.id,s->data.id=s));
        button(26,850,170,36,data.version==LMAType.V1?"LMA-01 / single":"LMA-02 / parallel",()->{data.version=data.version==LMAType.V1?LMAType.V2:LMAType.V1;changed(true);});
        button(204,850,174,36,"Edit briefing",()->prompt("Briefing",data.briefing,s->data.briefing=s));
        text(font,"Arms",26,838,Constants.UI6);
        button(234,801,66,32,"+ Arm",()->armCount(1),data.arms.length<MAX_ARMS,false);
        button(308,801,70,32,"- Arm",()->armCount(-1),data.arms.length>1,false);
        for(int i=0;i<data.arms.length;i++){
            final int a=i;TrialData.ArmData arm=data.arms[i];float y=758-i*44;
            text(small,"A"+(i+1),28,y+27,Constants.ARM_COLORS[i]);
            button(59,y,102,36,arm.type.name().replace("ARM",""),()->{arm.type=ArmType.values()[(arm.type.ordinal()+1)%ArmType.values().length];changed(false);});
            button(167,y,42,36,"-",()->{arm.deg-=45;changed(false);});
            button(215,y,76,36,arm.deg+"°",()->promptInt("Relative arm angle",arm.deg,-36000,36000,s->{arm.deg=Integer.parseInt(s);changed(false);}));
            button(297,y,42,36,"+",()->{arm.deg+=45;changed(false);});
            button(345,y,33,36,"^",()->moveArm(a,-1),i>0,false);
        }
        text(font,"Extraction requirements",26,576,Constants.UI6);
        button(26,517,110,38,"Min "+data.minCharge,()->promptInt("Minimum charge",data.minCharge,-3,data.maxCharge,s->{data.minCharge=Integer.parseInt(s);changed(false);}));
        button(145,517,110,38,"Max "+data.maxCharge,()->promptInt("Maximum charge",data.maxCharge,data.minCharge,3,s->{data.maxCharge=Integer.parseInt(s);changed(false);}));
        button(264,517,114,38,"Res "+data.requiredResonance,()->{data.requiredResonance=(data.requiredResonance+1)%4;changed(false);});
        text(font,"Place node",26,504,Constants.UI6);
        NodeType[] types=NodeType.values();
        for(int i=0;i<types.length;i++){
            final NodeType type=types[i];float x=26+(i%3)*119,y=447-(i/3)*38;
            button(x,y,111,32,type.name(),()->placeType=placeType==type?null:type,true,placeType==type);
            rect(x+4,y+5,3,22,NODE_COLORS[i]);
        }
        text(small,"Nodes: "+data.nodes.length+" / 64",26,349,Constants.UI5);
        button(188,318,86,31,"Prev",()->{if(data.nodes.length>0)selectedNode=selectedNode<0?data.nodes.length-1:(selectedNode+data.nodes.length-1)%data.nodes.length;},data.nodes.length>0,false);
        button(282,318,96,31,"Next",()->{if(data.nodes.length>0)selectedNode=(selectedNode+1)%data.nodes.length;},data.nodes.length>0,false);
        if(selectedNode>=0&&selectedNode<data.nodes.length){
            TrialData.NodeData n=data.nodes[selectedNode];
            text(font,"#"+(selectedNode+1)+"  "+n.type.name(),26,309,Constants.UI6);
            button(26,251,168,34,"X: "+coord(n.x),()->prompt("Node X",String.valueOf(n.x),s->{float v=Float.parseFloat(s);if(!finite(v))throw new IllegalArgumentException("Invalid coordinate");n.x=v;changed(false);}));
            button(202,251,176,34,"Y: "+coord(n.y),()->prompt("Node Y",String.valueOf(n.y),s->{float v=Float.parseFloat(s);if(!finite(v))throw new IllegalArgumentException("Invalid coordinate");n.y=v;changed(false);}));
            button(26,209,168,34,"Change type",()->{n.type=NodeType.values()[(n.type.ordinal()+1)%NodeType.values().length];changed(false);});
            button(202,209,176,34,"Delete node",()->deleteNode());
            button(26,167,168,34,"Earlier in order",()->moveNodeOrder(-1),selectedNode>0,false);
            button(202,167,176,34,"Later in order",()->moveNodeOrder(1),selectedNode<data.nodes.length-1,false);
        }else text(small,"Click a node to select / drag.",26,295,Constants.UI5);
        button(26,119,352,30,"Rotate entire setup",()->promptInt("Rotate arms and nodes by degrees",0,-360,360,s->{
            int deg=Integer.parseInt(s);float cos=MathUtils.cosDeg(deg),sin=MathUtils.sinDeg(deg);
            data.arms[0].deg+=deg;
            for(TrialData.NodeData n:data.nodes){float x=n.x,y=n.y;n.x=x*cos-y*sin;n.y=x*sin+y*cos;}
            changed(false);fit();
        }));
        button(26,80,168,38,snap?"Snap: 50":"Snap: off",()->snap=!snap);
        button(202,80,176,38,"Fit camera",()->fit());
    }
    private void renderField() {
        panel(FIELD.x,FIELD.y,FIELD.width,FIELD.height);
        sb.flush();ScissorStack.calculateScissors(uiCam,sb.getTransformMatrix(),FIELD,scissors);
        if(ScissorStack.pushScissors(scissors)){
            sb.setProjectionMatrix(cam.combined);
            float minX=worldX(FIELD.x),maxX=worldX(FIELD.x+FIELD.width),minY=worldY(FIELD.y),maxY=worldY(FIELD.y+FIELD.height);
            for(float x=(float)Math.floor(minX/GRID)*GRID;x<=maxX;x+=GRID)rect(x,minY,zoom,maxY-minY,Constants.UI3);
            for(float y=(float)Math.floor(minY/GRID)*GRID;y<=maxY;y+=GRID)rect(minX,y,maxX-minX,zoom,Constants.UI3);
            rect(-zoom,minY,2*zoom,maxY-minY,Constants.UI4);rect(minX,-zoom,maxX-minX,2*zoom,Constants.UI4);
            lma.render(sb);
            if(selectedNode>=0&&selectedNode<nodes.size()){
                Node n=nodes.get(selectedNode);outline(n.x-n.w/2-8,n.y-n.h/2-8,n.w+16,n.h+16,2*zoom,Constants.POSITIVE);
            }
            if(placeType!=null&&FIELD.contains(mx,my)){
                float x=snapped(worldX(mx)),y=snapped(worldY(my));outline(x-50,y-50,100,100,2*zoom,Constants.UI55);
            }
            sb.flush();ScissorStack.popScissors();sb.setProjectionMatrix(uiCam.combined);
        }
        rect(FIELD.x+1,FIELD.y+FIELD.height-42,FIELD.width-2,41,Constants.UI1);
        text(small,placeType==null?"FIELD  |  drag nodes / right-drag pan / scroll zoom":"PLACE "+placeType.name()+"  |  click field / Esc cancels",FIELD.x+12,FIELD.y+FIELD.height-11,Constants.UI55);
        rect(FIELD.x+1,FIELD.y+1,FIELD.width-2,30,Constants.UI1);
        text(small,"X "+coord(worldX(mx))+"  Y "+coord(worldY(my))+"     Charge "+lma.getCharge()+"     Resonance "+lma.getResonance()+"     "+lma.getOutcome(),FIELD.x+12,FIELD.y+23,Constants.UI55);
    }
    private void renderQueue() {
        panel(408,62,810,218);
        text(font,"Preview program",420,268,Constants.UI6);
        button(704,237,90,35,lma.isPlaying()?"Pause":"Play",()->{if(lma.isPlaying())lma.pause();else{if(lma.t>=lma.getEndTime())lma.jumpTo(0);lma.play();}});
        button(802,237,86,35,"Reset",()->lma.jumpTo(0));
        button(896,237,86,35,"Clear",()->clearQueue());
        text(small,"C "+lma.solver.cycleCount+" / I "+previewInstructions()+" / Cost "+previewCost(),994,260,Constants.UI55);
        rect(QX,220,QW*10,8,Constants.UI4);
        float end=lma.getEndTime();if(end>0)rect(QX,220,QW*10*MathUtils.clamp(lma.t/end,0,1),8,Constants.POSITIVE);
        hits.add(new Hit(QX,211,QW*10,24,()->{scrub=true;seek();}));
        for(int c=0;c<10;c++)text(small,String.valueOf(c+1),QX+c*QW+24,210,Constants.UI5);
        for(int a=0;a<queue.length;a++){
            final int arm=a;float y=QY-a*QH;
            text(small,"A"+(a+1)+" / "+(queue.length-a),420,y+25,Constants.ARM_COLORS[a]);
            for(int c=0;c<10;c++){
                final int col=c;Instruction ins=queue[a][c];String label=ins==Instruction.IDLE?"-":ins==Instruction.CW90?"R90":"L90";
                button(QX+c*QW,y,QW-4,QH-4,label,()->editCell(arm,col),true,ins!=Instruction.IDLE);
            }
        }
    }
    private int previewInstructions(){int n=0;for(Instruction[] row:queue)for(Instruction i:row)if(i!=Instruction.IDLE)n++;return n;}
    private int previewCost(){int c=2*lma.solver.cycleCount;for(int a=0;a<queue.length;a++)for(Instruction i:queue[a])if(i!=Instruction.IDLE)c+=queue.length-a;return c;}
    private void renderAnalysis() {
        text(heading,"Solver analysis",1248,977,Constants.UI6);
        button(1734,956,158,30,"Copy stats CSV",()->copyStats(),analyzer!=null,false);
        button(1248,918,104,36,"Depth "+depthLimit,()->promptInt("Maximum search depth",depthLimit,1,10,s->{depthLimit=Integer.parseInt(s);invalidate();}));
        button(1360,918,176,36,includeIdle?"Idle cycles: on":"Idle cycles: off",()->{includeIdle=!includeIdle;invalidate();});
        button(1544,918,160,36,analyzer!=null&&analyzer.isRunning()?"Cancel":"Calculate",()->calculate());
        button(1712,918,180,36,"Use best targets",()->useTargets(),analyzer!=null,false);
        String state=analyzer==null?"Not calculated":analyzer.getStatus();
        text(small,shorten(state,76),1248,903,Constants.UI55);
        if(analyzer!=null){
            text(small,"Depth "+analyzer.getCompletedDepth()+" / "+analyzer.getDepthLimit()+" complete  |  "+analyzer.getTransitions()+" transitions",1248,878,Constants.UI5);
            text(small,"Actions/cycle: "+analyzer.getActionCount()+"  |  Active states: "+analyzer.getFrontierSize()+"  |  "+(Math.round(analyzer.getSeconds()*10)/10f)+"s",1248,854,Constants.UI5);
        }else text(small,"Only fully searched depths are reported.",1248,878,Constants.UI5);
        text(small,"CYCLES",1250,822,Constants.UI5);
        text(small,"SOLUTIONS",1317,822,Constants.UI5);
        text(small,"MIN I",1534,822,Constants.UI5);
        text(context.getSmallLabelFont(),"MIN COST",1596,821,Constants.UI5);
        text(small,"<= TARGET COST",1684,822,Constants.UI5);
        BigInteger max=BigInteger.ZERO;
        if(analyzer!=null)for(int d=0;d<=analyzer.getCompletedDepth();d++)max=max.max(analyzer.getRow(d).total);
        for(int d=0;d<=10;d++){
            final int depth=d;float y=786-d*28;
            TrialAnalyzer.Row row=analyzer==null?null:analyzer.getRow(d);
            rect(1248,y,644,26,selectedDepth==d?Constants.UI4:d%2==0?Constants.UI3:Constants.UI2);
            if(row!=null&&row.total.signum()>0&&max.signum()>0){
                // Width is logarithmic; exact integer count is written over it.
                float fraction=(float)(Math.log1p(row.total.doubleValue())/Math.log1p(max.doubleValue()));
                rect(1314,y+2,211*fraction,22,Constants.POSITIVE30);
            }
            text(small,String.valueOf(d),1264,y+20,Constants.UI6);
            text(context.getSmallLabelFont(),row==null?"-":row.total.toString(),1320,y+19,Constants.UI6);
            text(small,row==null||row.minInstructions<0?"-":String.valueOf(row.minInstructions),1538,y+20,Constants.UI55);
            text(small,row==null||row.minCost<0?"-":String.valueOf(row.minCost),1608,y+20,Constants.UI55);
            // Counts can be wide; use the smaller font for this column.
            text(context.getSmallLabelFont(),row==null?"-":row.atMost(data.targetCost).toString(),1684,y+19,Constants.UI55);
            hits.add(new Hit(1248,y,644,26,()->selectedDepth=depth));
        }
        int minC=-1,minI=Integer.MAX_VALUE,minCost=Integer.MAX_VALUE;
        if(analyzer!=null)for(int d=0;d<=analyzer.getCompletedDepth();d++){
            TrialAnalyzer.Row r=analyzer.getRow(d);if(r.minCost>=0){if(minC<0)minC=d;minI=Math.min(minI,r.minInstructions);minCost=Math.min(minCost,r.minCost);}
        }
        text(small,"Best searched:  cycles "+(minC<0?"-":minC)+"   instructions "+(minC<0?"-":minI)+"   cost "+(minC<0?"-":minCost),1248,474,Constants.UI6);
        text(small,totalCostHistogram?"Total cost | 0-"+(analyzer==null?0:analyzer.getCompletedDepth())+" cycles":"Cost | "+selectedDepth+" cycles (log count)",1248,445,Constants.UI55);
        button(1692,429,100,30,"Single",()->totalCostHistogram=false,true,!totalCostHistogram);
        button(1796,429,96,30,"Total",()->totalCostHistogram=true,true,totalCostHistogram);
        TrialAnalyzer.Row row=analyzer==null?null:analyzer.getRow(selectedDepth);
        CostHistogram histogram=buildCostHistogram();
        renderCostChart(histogram,1248,323,644,100);
        if(histogram!=null&&histogram.total.signum()>0){
            BigInteger pass=histogram.atMost(data.targetCost);
            double pct=100*pass.doubleValue()/histogram.total.doubleValue();
            text(small,"At or below target: "+pass+" / "+histogram.total,1248,294,Constants.UI55);
            text(small,"Share: "+(Math.round(pct*100)/100.0)+"%   |   Cheapest count: "+histogram.atCost(histogram.minCost),1248,270,Constants.UI55);
        }else text(small,histogram==null?"Select a fully searched depth.":totalCostHistogram?"No successful programs in completed depths.":"No successful programs at this depth.",1248,294,Constants.UI5);
        text(font,"Production targets",1248,231,Constants.UI6);
        renderDifficulty(minC, minI);
        button(1248,176,196,38,"Cycles: "+data.targetCycles,()->promptInt("Target cycles",data.targetCycles,0,10,s->data.targetCycles=Integer.parseInt(s)));
        button(1452,176,216,38,"Instructions: "+data.targetInstructions,()->promptInt("Target instructions",data.targetInstructions,0,40,s->data.targetInstructions=Integer.parseInt(s)));
        button(1676,176,216,38,"Cost: "+data.targetCost,()->promptInt("Target cost",data.targetCost,0,120,s->data.targetCost=Integer.parseInt(s)));
        button(1248,125,260,38,hideExamples?"Examples: hidden":"Examples: enabled",()->hideExamples=!hideExamples);
        button(1516,125,376,38,"Preview cheapest at selected depth",()->loadExample(),!hideExamples&&row!=null&&row.minCost>=0,false);
        text(small,"Counts stop at first success; failures are discarded.",1248,110,Constants.UI5);
        text(small,"No trailing commands counted. Targets may be independent.",1248,86,Constants.UI5);
    }
    private void copyStats(){
        if(analyzer==null)return;
        StringBuilder b=new StringBuilder("cycles,total_solutions,min_instructions,min_cost,cost_bin,solutions_at_cost,target_cost,solutions_at_or_below_target\n");
        for(int d=0;d<=analyzer.getCompletedDepth();d++){
            TrialAnalyzer.Row r=analyzer.getRow(d);
            String prefix=d+","+r.total+","+(r.minInstructions<0?"":r.minInstructions)+","+(r.minCost<0?"":r.minCost)+",";
            if(r.total.signum()==0)b.append(prefix).append(",0,").append(data.targetCost).append(",0\n");
            else for(int c=r.minCost;c<r.costs.length;c++)if(r.atCost(c).signum()>0)
                b.append(prefix).append(c).append(',').append(r.atCost(c)).append(',').append(data.targetCost).append(',').append(r.atMost(data.targetCost)).append('\n');
        }
        try{Gdx.app.getClipboard().setContents(b.toString());message="Copied exact statistics for completed depths as CSV.";}
        catch(Exception ex){message="Clipboard unavailable: "+ex.getMessage();}
    }
    /** Display-only histogram. Never includes partially searched depths. */
    private static final class CostHistogram {
        final BigInteger[] costs;
        BigInteger total=BigInteger.ZERO;
        int minCost=-1;
        CostHistogram(int size){costs=new BigInteger[size];Arrays.fill(costs,BigInteger.ZERO);}
        void add(TrialAnalyzer.Row row){
            total=total.add(row.total);
            if(row.minCost>=0&&(minCost<0||row.minCost<minCost))minCost=row.minCost;
            for(int c=0;c<row.costs.length;c++){
                BigInteger n=row.atCost(c);
                if(n.signum()!=0)costs[c]=costs[c].add(n);
            }
        }
        BigInteger atCost(int c){return c>=0&&c<costs.length?costs[c]:BigInteger.ZERO;}
        BigInteger atMost(int target){
            BigInteger count=BigInteger.ZERO;
            for(int c=0;c<costs.length&&c<=target;c++)count=count.add(costs[c]);
            return count;
        }
    }
    private CostHistogram buildCostHistogram(){
        if(analyzer==null)return null;
        int first=totalCostHistogram?0:selectedDepth;
        int last=totalCostHistogram?analyzer.getCompletedDepth():selectedDepth;
        TrialAnalyzer.Row lastRow=analyzer.getRow(last);
        if(lastRow==null)return null;
        CostHistogram histogram=new CostHistogram(lastRow.costs.length);
        for(int d=first;d<=last;d++)histogram.add(analyzer.getRow(d));
        return histogram;
    }
    private void renderCostChart(CostHistogram row,float x,float y,float w,float h) {
        rect(x,y,w,h,Constants.UI1);
        if(row==null||row.total.signum()==0)return;
        int min=row.minCost,max=row.costs.length-1;
        while(max>min&&row.atCost(max).signum()==0)max--;
        int bins=max-min+1;float step=w/bins;
        BigInteger peak=BigInteger.ZERO;for(int c=min;c<=max;c++)peak=peak.max(row.atCost(c));
        for(int c=min;c<=max;c++){
            BigInteger n=row.atCost(c);if(n.signum()==0)continue;
            float bh=(float)(h*Math.log1p(n.doubleValue())/Math.log1p(peak.doubleValue()));
            rect(x+(c-min)*step+1,y,Math.max(1,step-2),bh,c<=data.targetCost?Constants.ACCEPT:Constants.UI5);
        }
        text(small,String.valueOf(min),x,y-3,Constants.UI5);
        if(max!=min)textRight(small,String.valueOf(max),x,y-3,w,Constants.UI5);
        if(mx>=x&&mx<x+w&&my>=y&&my<=y+h){
            int c=min+Math.min(bins-1,(int)((mx-x)/step));
            rect(x+(c-min)*step,y,2,h,Constants.UI6);
            text(small,"Cost "+c+": "+row.atCost(c)+" solutions",x+8,y+h-8,Constants.UI6);
        }
    }
    private void panel(float x,float y,float w,float h){rect(x,y,w,h,Constants.UI2);outline(x,y,w,h,2,Constants.UI4);}
    private void rect(float x,float y,float w,float h,Color c){sb.setColor(c);sb.draw(pixel,x,y,w,h);}
    private void outline(float x,float y,float w,float h,float t,Color c){rect(x,y,w,t,c);rect(x,y+h-t,w,t,c);rect(x,y,t,h,c);rect(x+w-t,y,t,h,c);}
    private void text(BitmapFont f,String s,float x,float y,Color c){f.setColor(c);f.draw(sb,s==null?"":s,x,y);}
    private void textRight(BitmapFont f,String s,float x,float y,float w,Color c){f.setColor(c);f.draw(sb,s,x,y,w,Align.right,false);}
    private void button(float x,float y,float w,float h,String label,Runnable action){button(x,y,w,h,label,action,true,false);}
    private void button(float x,float y,float w,float h,String label,Runnable action,boolean enabled,boolean selected){
        boolean hover=enabled&&mx>=x&&mx<=x+w&&my>=y&&my<=y+h;
        rect(x,y,w,h,!enabled?Constants.UI2:hover||selected?Constants.UI4:Constants.UI3);
        outline(x,y,w,h,1,hover?Constants.UI55:selected?Constants.POSITIVE:Constants.UI4);
        small.setColor(enabled?Constants.UI6:Constants.UI5);small.draw(sb,label,x,y+h/2+small.getCapHeight()/2,w,Align.center,false);
        if(enabled)hits.add(new Hit(x,y,w,h,action));
    }
    private static String shorten(String s,int max){if(s==null)return "";return s.length()<=max?s:s.substring(0,max-3)+"...";}
    private static String coord(float n){return String.valueOf(Math.round(n*10)/10f);}

    /** Uses a fixed near-optimal window, independent of the displayed histogram. */
    private void renderDifficulty(int minCycles, int minInstructions) {
        int score = -1;
        if (analyzer != null && minCycles >= 0) {
            int last = Math.min(LMA.MAX_CYCLES, minCycles + 2);
            if (analyzer.getCompletedDepth() >= last) {
                double effective = 0;
                BigInteger total = BigInteger.ZERO;
                BigInteger qualifying = BigInteger.ZERO;
                for (int d = minCycles; d <= last; d++) {
                    TrialAnalyzer.Row row = analyzer.getRow(d);
                    effective += row.total.doubleValue() * Math.pow(0.25, d - minCycles);
                    total = total.add(row.total);
                    qualifying = qualifying.add(row.atMost(data.targetCost));
                }
                if (total.signum() > 0) {
                    double ratio = qualifying.doubleValue() / total.doubleValue();
                    score = estimatedDifficulty(minCycles, minInstructions, effective, ratio);
                }
            }
        }
        String label = score < 0 ? "Difficulty: -- / 100" :
            "Difficulty: " + score + " / 100";
        Color color = score < 0 ? Constants.UI5 : score < 30 ? Constants.ACCEPT :
            score < 70 ? Constants.RESONANCE : Constants.DANGER;
        textRight(small, label, 1516, 231, 376, color);
        rect(1660, 218, 232, 4, Constants.UI4);
        if (score >= 0) rect(1660, 218, 232 * score / 100f, 4, color);
        if (score < 0 && minCycles >= 0) {
            textRight(context.getSmallLabelFont(), "Search through cycle " + Math.min(LMA.MAX_CYCLES, minCycles + 2), 1516, 251, 376, Constants.UI5);
        }
    }

    private int estimatedDifficulty(
        int minCycles,
        int minInstructions,
        double effectiveSolutions,
        double costQualificationRatio
    ) {
        float depth = clamp((minCycles - 1) / 9f);
        float complexity = clamp((minInstructions - 1) / 19f);

        float scarcity = clamp((float) (
            1 - Math.log10(Math.max(1, effectiveSolutions)) / 4
        ));

        float optimization = (float) Math.sqrt(
            1 - clamp((float) costQualificationRatio)
        );

        float score =
            depth        * 0.30f
                + complexity   * 0.20f
                + scarcity     * 0.35f
                + optimization * 0.15f;

        return 1 + Math.round(score * 99);
    }

    private float clamp(float v) {
        return MathUtils.clamp(v, 0f, 1f);
    }
}
