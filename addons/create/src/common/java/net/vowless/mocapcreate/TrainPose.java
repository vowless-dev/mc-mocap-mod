package net.vowless.mocapcreate;

//? if >=1.21.11 {
import com.zurrtum.create.Create;
import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import com.zurrtum.create.content.trains.entity.Carriage;
import com.zurrtum.create.content.trains.entity.CarriageBogey;
import com.zurrtum.create.content.trains.entity.CarriageContraptionEntity;
import com.zurrtum.create.content.trains.entity.Train;
import com.zurrtum.create.content.trains.entity.TravellingPoint;
import com.zurrtum.create.content.trains.graph.TrackEdge;
import com.zurrtum.create.content.trains.graph.TrackNode;
import com.zurrtum.create.content.trains.graph.TrackNodeLocation;
//?} elif <1.21.11 {
/*import com.simibubi.create.Create;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageBogey;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TravellingPoint;
import com.simibubi.create.content.trains.graph.TrackEdge;
import com.simibubi.create.content.trains.graph.TrackNode;
import com.simibubi.create.content.trains.graph.TrackNodeLocation;
*///?}
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} elif <1.21.11 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Place of all wheels of the train on the tracks, for the train that the recorded player is on. */
public class TrainPose implements MocapStateAction
{
	private static final double PRECISION = 0.0005;
	private static final int NEW_EDGE = 1, DIMENSION = 2, UPSIDE_DOWN = 4;
	private final @Nullable UUID train;
	private final float speed;
	private final List<Point> points;

	private TrainPose(@Nullable UUID train, float speed, List<Point> points)
	{
		this.train = train;
		this.speed = speed;
		this.points = points;
	}

	public TrainPose(Reader reader)
	{
		train = reader.readBoolean() ? reader.readUUID() : null;
		speed = train != null ? reader.readFloat() : 0.0f;
		int count = train != null ? reader.readPackedInt() : 0;

		points = new ArrayList<>(count);
		Point previous = null;
		for (int i = 0; i < count; i++)
		{
			previous = Point.read(reader, previous);
			points.add(previous);
		}
	}

	public static TrainPose fromEntity(Entity entity)
	{
		//? if >=1.21.11 {
		ReportedPosition.Found reported = entity.isPassenger() ? null : ReportedPosition.get(entity); // see ReportedPosition
		AbstractContraptionEntity contraption = entity.getVehicle() instanceof AbstractContraptionEntity vehicle ? vehicle
				: reported != null ? reported.contraption() : ContraptionPosition.getContraptionBelow(entity);
		//?} elif <1.21.11 {
		/*AbstractContraptionEntity contraption = entity.getVehicle() instanceof AbstractContraptionEntity vehicle ? vehicle : ContraptionPosition.getContraptionBelow(entity);
		*///?}
		Train train = contraption instanceof CarriageContraptionEntity carriage && carriage.trainId != null ? Create.RAILWAYS.trains.get(carriage.trainId) : null;
		if (System.getenv("MOCAP_CREATE_DEBUG") != null) { System.out.println("TPDEBUG tick " + entity.level().getGameTime() + " reported " + (reported != null) + " contraption " + (contraption != null) + " train " + (train != null) + " speed " + (train != null ? train.speed : 0)); }
		if (train == null || train.derailed || train.graph == null) { return new TrainPose(null, 0.0f, List.of()); }

		List<Point> points = new ArrayList<>();
		for (TravellingPoint point : getPoints(train))
		{
			if (point.node1 == null || point.node2 == null) { return new TrainPose(null, 0.0f, List.of()); }
			points.add(new Point(Node.of(point.node1), Node.of(point.node2), (float)point.position, point.upsideDown));
		}
		return new TrainPose(train.id, (float)train.speed, points);
	}

	private static List<TravellingPoint> getPoints(Train train)
	{
		List<TravellingPoint> points = new ArrayList<>();
		for (Carriage carriage : train.carriages)
		{
			addPoints(points, carriage.leadingBogey());
			if (carriage.isOnTwoBogeys()) { addPoints(points, carriage.trailingBogey()); }
		}
		return points;
	}

	private static void addPoints(List<TravellingPoint> points, CarriageBogey bogey)
	{
		points.add(bogey.leading());
		points.add(bogey.trailing());
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		TrainPose previous = (TrainPose)previousAction;
		if (!Objects.equals(train, previous.train) || points.size() != previous.points.size()) { return true; }
		if (Math.abs(speed - previous.speed) > PRECISION) { return true; }
		for (int i = 0; i < points.size(); i++)
		{
			Point point = points.get(i), previousPoint = previous.points.get(i);
			if (!point.isOnSameEdge(previousPoint) || Math.abs(point.position - previousPoint.position) > PRECISION) { return true; }
		}
		return false;
	}

	@Override public boolean shouldBeInitialized()
	{
		return train != null;
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addBoolean(train != null);
		if (train == null) { return; }
		writer.addUUID(train);
		writer.addFloat(speed);
		writer.addPackedInt(points.size());

		Point previous = null;
		for (Point point : points)
		{
			point.write(writer, previous);
			previous = point;
		}
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		Entity entity = ctx.getEntity();
		if (System.getenv("MOCAP_CREATE_DEBUG") != null) { System.out.println("TPEXEC tick " + (entity != null ? entity.level().getGameTime() : -1) + " moved " + (entity != null && ContraptionPlayback.isMoved(ctx)) + " train " + (train != null)); }
		if (entity == null || ContraptionPlayback.isMoved(ctx)) { return Result.IGNORED; }

		// after leaving it the train moves on its own again
		ContraptionPlayback.setTrain(entity, train != null ? this : null, ctx);
		return Result.OK;
	}

	/** Does nothing if the train or its tracks don't exist anymore. */
	void apply(Level level)
	{
		Train createTrain = findTrain();
		if (createTrain == null) { return; }

		List<TravellingPoint> trainPoints = getPoints(createTrain);
		if (trainPoints.size() != points.size()) { return; } // it was assembled again with other carriages

		List<TravellingPoint> targets = new ArrayList<>();
		for (Point point : points)
		{
			TravellingPoint target = point.find(createTrain);
			if (target == null) { return; }
			targets.add(target);
		}

		if (createTrain.getCurrentStation() != null && speed != 0.0f) { createTrain.leaveStation(); }
		for (int i = 0; i < targets.size(); i++)
		{
			TravellingPoint point = trainPoints.get(i), target = targets.get(i);
			point.node1 = target.node1;
			point.node2 = target.node2;
			point.edge = target.edge;
			point.position = target.position;
			point.upsideDown = target.upsideDown;
		}
		createTrain.speed = createTrain.targetSpeed = speed; // for sounds and signals

		for (Carriage carriage : createTrain.carriages)
		{
			carriage.updateContraptionAnchors();
			carriage.alignEntity(level);
		}
	}

	/** Otherwise it would drive on without anyone after the playback. */
	void stop()
	{
		Train createTrain = findTrain();
		if (createTrain != null) { createTrain.speed = createTrain.targetSpeed = 0.0; }
	}

	private @Nullable Train findTrain()
	{
		Train createTrain = Create.RAILWAYS.trains.get(train);
		return createTrain != null && !createTrain.derailed && createTrain.graph != null ? createTrain : null;
	}

	/** Position between two nodes of the tracks. */
	private record Point(Node node1, Node node2, float position, boolean upsideDown)
	{
		private boolean isOnSameEdge(@Nullable Point other)
		{
			return other != null && node1.equals(other.node1) && node2.equals(other.node2) && upsideDown == other.upsideDown;
		}

		private void write(Writer writer, @Nullable Point previous)
		{
			boolean newEdge = !isOnSameEdge(previous);
			boolean hasDimension = newEdge && (previous == null || !previous.node2.dimension.equals(node1.dimension) || !node1.dimension.equals(node2.dimension));
			writer.addByte((byte)((newEdge ? NEW_EDGE : 0) | (hasDimension ? DIMENSION : 0) | (upsideDown ? UPSIDE_DOWN : 0)));
			writer.addFloat(position);
			if (!newEdge) { return; }
			node1.write(writer, hasDimension);
			node2.write(writer, hasDimension);
		}

		private static Point read(Reader reader, @Nullable Point previous)
		{
			int flags = reader.readByte();
			float position = reader.readFloat();
			boolean upsideDown = (flags & UPSIDE_DOWN) != 0, hasDimension = (flags & DIMENSION) != 0;
			if ((flags & NEW_EDGE) == 0) { return new Point(previous.node1, previous.node2, position, upsideDown); }

			String dimension = previous != null ? previous.node2.dimension : "";
			return new Point(Node.read(reader, hasDimension, dimension), Node.read(reader, hasDimension, dimension), position, upsideDown);
		}

		private @Nullable TravellingPoint find(Train train)
		{
			TrackNode trackNode1 = node1.find(train), trackNode2 = node2.find(train);
			TrackEdge edge = trackNode1 != null && trackNode2 != null ? train.graph.getConnectionsFrom(trackNode1).get(trackNode2) : null;
			return edge != null ? new TravellingPoint(trackNode1, trackNode2, edge, position, upsideDown) : null;
		}
	}

	/** Create saves the doubled position, as nodes can be in the middle of an edge of a block. */
	private record Node(int x, int y, int z, int offset, String dimension)
	{
		private static Node of(TrackNode node)
		{
			TrackNodeLocation location = node.getLocation();
			//? if >=1.21.11 {
			return new Node(location.getX(), location.getY(), location.getZ(), location.yOffsetPixels, location.dimension.identifier().toString());
			//?} elif <1.21.11 {
			/*return new Node(location.getX(), location.getY(), location.getZ(), location.yOffsetPixels, location.dimension.location().toString());
			*///?}
		}

		private void write(Writer writer, boolean withDimension)
		{
			writer.addInt(x);
			writer.addInt(y);
			writer.addInt(z);
			writer.addByte((byte)offset);
			if (withDimension) { writer.addString(dimension); }
		}

		private static Node read(Reader reader, boolean hasDimension, String defaultDimension)
		{
			return new Node(reader.readInt(), reader.readInt(), reader.readInt(), reader.readByte(), hasDimension ? reader.readString() : defaultDimension);
		}

		private @Nullable TrackNode find(Train train)
		{
			//? if >=1.21.11 {
			Identifier id = Identifier.tryParse(dimension);
			//?} elif <1.21.11 {
			/*ResourceLocation id = ResourceLocation.tryParse(dimension);
			*///?}
			if (id == null) { return null; }
			TrackNodeLocation location = new TrackNodeLocation(x / 2.0, y / 2.0, z / 2.0).in(ResourceKey.create(Registries.DIMENSION, id));
			location.yOffsetPixels = offset;
			return train.graph.locateNode(location);
		}
	}
}
