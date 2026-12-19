//package org.firstinspires.ftc.teamcode;
//
//
//// --- FTC SDK imports you'll typically need ---
//// import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//// import com.qualcomm.robotcore.eventloop.opmode.TeleOp;   // or @Autonomous
//// import com.qualcomm.robotcore.hardware.DcMotor;
//// import com.qualcomm.robotcore.hardware.Servo;
//// import com.qualcomm.robotcore.hardware.IMU;
//// import com.qualcomm.robotcore.util.ElapsedTime;
//
///*
// * OP MODE SKELETON (event-driven, non-blocking)
// *
// * The SDK calls init()/loop()/stop() for you, repeatedly and on its own
// * schedule. loop() MUST return quickly every call — no sleep(), no long
// * waits. Anything that used to be "wait N ms, then do the next step" has
// * to become a state machine: store an ElapsedTime (or a target timestamp)
// * in a field, and on each loop() call just check "has enough time passed
// * yet / has the hardware reported busy==false yet" before advancing to
// * the next state. This is the style PedroPathing's Follower requires,
// * because follower.update() must be called every single tick to keep
// * the robot tracking its path.
// *
// * See SkeletonLinearOpMode.java for the simpler, blocking alternative.
// */
//
//import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
//import com.qualcomm.robotcore.hardware.Servo;
//
//import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
//import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
//import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
//import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
//
//import java.util.List;
//
//@Autonomous(name = "BioBuzz187 2026 AUTOMODE", group = "Robot")
//public class BioBuzzAutoMode extends OpMode {
//
//    // =====================================================================
//    // 1. HARDWARE DEVICE DECLARATIONS
//    // =====================================================================
//
//    // -- Drivetrain (mecanum) --
//    // private DcMotor leftFrontDrive;
//    // private DcMotor leftBackDrive;
//    // private DcMotor rightFrontDrive;
//    // private DcMotor rightBackDrive;
//    private Servo rgbIndicator;
//
//    // Define easy-to-read positional constants based on the goBILDA PWM table
//
//    private static final double SOLID_RED    = 0.12; // Diagnostics / Error
//    private static final double SOLID_BLUE   = 0.50; // Active State
//
//    private boolean BlueTeam=true;
//    private MecanumDrive XYdrive;
//
//    private HiveDetector9001 Limelight;
//    GoBildaPinpointDriver Odometry;
//
//    private boolean auto_mave;
//
//    private BioBuzzColorDistanceSensor cdSensor;
//    private class Vector2 {
//        public double x;
//        public double y;
//
//        // Default constructor (0, 0)
//        public Vector2() {
//            this.x = 0;
//            this.y = 0;
//        }
//
//        // Constructor with coordinates
//        public Vector2(double x, double y) {
//            this.x = x;
//            this.y = y;
//        }
//    }
//
//
//
//    private Servo snowPlowServo;
//
//    private double odom_end_pos_x;
//    private double odom_end_pos_y;
//
//    // -- Subsystems (rename/add per robot) --
//    // private DcMotor intakeMotor;
//    // private DcMotorEx revolverMotor;
//    // private DcMotorEx launchMotor;
//    // private Servo    kickerServo;
//
//    // -- Sensors --
//    // private IMU imu;
//    // private NormalizedColorSensor colorSensor;
//
//    // =====================================================================
//    // 2. STATE — because loop() can't block, anything you'd normally track
//    //    as a local variable inside a sequential routine has to live here
//    //    as a field instead, so it survives between loop() calls.
//    // =====================================================================
//    // private ElapsedTime stateTimer = new ElapsedTime();
//    // private int currentState = 0;
//    // private boolean someStepDoneYet = false;
//
//
//
//    // @Override
//    public void init() {
//        // =================================================================
//        // 3. HARDWARE MAP LOOKUP + ONE-TIME CONFIGURATION
//        //    Runs exactly once, right after INIT is pressed on the DS.
//        //    Same content as steps 2+3 in the LinearOpMode skeleton.
//        // =================================================================
//
//
////        cdSensor = hardwareMap.get(BioBuzzColorDistanceSensor.class, "colordistanceSensor");
//        // You need to initialize it
//        Odometry = hardwareMap.get(GoBildaPinpointDriver.class, "Odometry");
//        Odometry.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
//        Odometry.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);
//        Odometry.setPosition(new Pose2D(DistanceUnit.METER, 0, 0, AngleUnit.DEGREES, 0)); //Tare Odom position
//        odom_end_pos_x = 1.0;
//        odom_end_pos_y = -1.0;
//
//        Limelight = new HiveDetector9001(hardwareMap, "limelight");
//        XYdrive = new MecanumDrive(hardwareMap, "FrontLeft", "BackLeft", "FrontRight", "BackRight");
//        // 3 -- BackRight, 2 -- BackLeft, 1 -- FrontRight, 0 -- FrontLeft //
//
//    }
//
//    // @Override
//    public void init_loop() {
//        // =================================================================
//        // 4. (OPTIONAL) Runs repeatedly between INIT and PLAY.
//        //    Must not block. Useful for e.g. showing live sensor/dashboard
//        //    telemetry before the match starts. Leave empty if unneeded.
//        // =================================================================
//    }
//
//    // @Override
//    public void start() {
//        // =================================================================
//        // 5. Runs exactly once, right when PLAY is pressed.
//        //    Reset timers/state here so they start counting from "now".
//        // =================================================================
//    }
//
//
//    // @Override
//    public void loop() {
//        // =================================================================
//        // 6. MAIN LOOP — called repeatedly (nominally every ~20ms) until
//        //    the OpMode is stopped. MUST NOT BLOCK.
//        // =================================================================
//        if (Odometry.getPosition().getX(DistanceUnit.METER) != odom_end_pos_x) {
//            XYdrive.driveXY(odom_end_pos_x, 0.0, 0.0);
//        }else if (Odometry.getPosition().getY(DistanceUnit.METER) != odom_end_pos_y) {
//            XYdrive.driveXY(0.0, odom_end_pos_y, 0.0);
//        }
//
//        Odometry.update();
//
//        if (gamepad1.rightTriggerWasPressed()) {
//
//            if (BlueTeam) {
//                rgbIndicator.setPosition(SOLID_RED);
//                BlueTeam=false;
//            } else {
//                rgbIndicator.setPosition(SOLID_BLUE);
//                BlueTeam=true;
//            }
//        }
//    }
//
//    // @Override
//    public void stop() {
//        // =================================================================
//        // 7. Runs exactly once when the OpMode ends (STOP pressed, or
//        //    match time expires). Put safety/cleanup here — e.g. make sure
//        //    every motor is explicitly set to zero power.
//        // =================================================================
//
//        XYdrive.stop();
//        snowPlowServo.setPosition(0.0);
//    }
//
//
//}
package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierCurve;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathBuilder;
import com.pedropathing.paths.PathChain;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;


@Autonomous(name = "BioBuzz187 2026 AUTOMODE Blue", group = "Robot")
public class BioBuzzAutoModeBlue extends OpMode {
    private Follower follower;
    private PathChain path1;
    private final Pose startPose1 = new Pose(9.1549,0, Math.toRadians(0));
    private final Pose endPose1 = new Pose(95,55, Math.toRadians(-90));
    private final Pose path1Control1 = new Pose(38.1221, 32, Math.toRadians(-45));
    private Servo rgbIndicator;

    private Servo turretServo;
    private static final double SOLID_RED  = 0.277; // Diagnostics / Error
    private static final double SOLID_BLUE = 0.63; // Active State
    private boolean BlueTeam = true;
    private HiveDetector9001 Limelight;
    private BioBuzzColorDistanceSensor cdSensor;
    private Servo snowPlowServo;
    private int currentState = 0;

    private double latest_camera_correction_x;

    private double increasing_value;

    private AtomicInteger targetedTag = new AtomicInteger();


    @Override
    public void init() {

        turretServo = hardwareMap.get(Servo.class, "turret_servo");

//        GoBildaPinpointDriver odo = hardwareMap.get(GoBildaPinpointDriver.class, "Odometry");
//
//// 1. Set encoder resolution (ticks per mm) or use a preset pod type
//        odo.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
//// Or custom: odo.setEncoderResolution(ticksPerMm);
//
//// 2. Set pod offsets from the robot's tracking center (X pod left distance, Y pod forward distance)
//        odo.setOffsets(152.4, 177.8, DistanceUnit.MM); // in mm (or use DistanceUnit where supported)
//
//// 3. Reverse encoders if needed so forward and left strafe read positive
//        odo.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
//                GoBildaPinpointDriver.EncoderDirection.REVERSED);

// 4. Calibrate IMU and reset position (keep the robot completely still)
//        odo.recalibrateIMU();
//        odo.resetPosAndIMU();


        follower = org.firstinspires.ftc.teamcode.Constants.createFollower(hardwareMap);
        follower.setStartingPose(startPose1);
        follower.setMaxPower(1);
        path1 = new PathBuilder(follower)
                .addPath(
                        new BezierCurve(
                                startPose1,
                                path1Control1,
                                endPose1
                        ) {
                        }
                )
                .setLinearHeadingInterpolation(startPose1.getHeading(), endPose1.getHeading())
                .build();

  //      Limelight = new HiveDetector9001(hardwareMap, "limelight");

        // rgbIndicator = hardwareMap.get(Servo.class, "rgbIndicator");
        telemetry.addData("State", currentState);
        telemetry.addData("X (in)", follower.getPose().getX());
        telemetry.addData("Y (in)", follower.getPose().getY());
        telemetry.addData("Heading (deg)", Math.toDegrees(follower.getPose().getHeading()));
        telemetry.update();
    }

    @Override
    public void init_loop() {
        rgbIndicator.setPosition(BlueTeam ? SOLID_BLUE : SOLID_RED);
    }

    @Override
    public void start() {

        turretServo.setPosition(0.5);

        currentState = 1;
        follower.followPath(path1);
    }

    @Override
    public void loop() {

        increasing_value += 0.1;

        Map<Integer, AprilTag187> apriltagsdata = Limelight.GetLatestResults();

        latest_camera_correction_x = 0.5;


        ArrayList<Integer> apriltagids;

        //create int array of all apriltag keys
        int[] keys = apriltagsdata.keySet().stream()
                .mapToInt(Integer::intValue)
                .toArray();

        //will be set to true if a
        boolean targetTagVisible = false;

        for (int key : keys) {
            telemetry.addData("", key);
            if (key == targetedTag.get()){
                targetTagVisible = true;
            }
        }

        if (!targetTagVisible) {
            //make targetedTag able to be overwritten by setting it to zero (none)
            targetedTag.set(0);
        }

        //targetedTag.set(34); //only use this if you want to lock on to one forever.




        apriltagsdata.forEach((key, apriltag) -> {
            double pitchtolerance = 45.0;
            if ((apriltag.pose.getOrientation().getPitch() < pitchtolerance) && ((targetedTag.get() == apriltag.id) || (targetedTag.get() == 0))) {
                if (Objects.equals(apriltag.getQuadrant(), "Red Audience") || Objects.equals(apriltag.getQuadrant(), "Red Scoring")) {
                    if (!BlueTeam) {
                        targetedTag.set(apriltag.id);
                        latest_camera_correction_x += 0.002 + apriltag.tx / 360;
                        telemetry.addData("TX: ", apriltag.tx);
                    }
                } else if (Objects.equals(apriltag.getQuadrant(), "Blue Audience") || Objects.equals(apriltag.getQuadrant(), "Blue Scoring")) {
                    if (BlueTeam) {
                        targetedTag.set(apriltag.id);
                        latest_camera_correction_x += 0.002 + apriltag.tx / 360;
                        telemetry.addData("TX: ", apriltag.tx);
                    }
                }
            }
        });

        if (targetedTag.get() == 0) {
            latest_camera_correction_x = 0.5 + Math.sin(increasing_value / 5) / 5;
        }


        latest_camera_correction_x = Range.clip(latest_camera_correction_x, 0.1, 0.9);
        telemetry.addData("LatestCC", latest_camera_correction_x);
        turretServo.setPosition(latest_camera_correction_x);



        follower.update();

        switch (currentState) {
            case 1:
                if (!follower.isBusy()) {
                    currentState = 2;
                }
                break;

            case 2:
                break;
        }


    }

    @Override
    public void stop() {
    }
}