package org.firstinspires.ftc.teamcode;
import com.acmerobotics.dashboard.FtcDashboard;
import
        com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.time.Duration;

@Autonomous(name="CaeserAutoWaiter", group = "Titan's AutoOp")
public class CaeserAutoWaiter extends LinearOpMode {
    public static final double FAST_POWER_FRACTION = 1.0;
    public static final double HALF_POWER_FRACTION = 0.5;
    public static final double SLOW_POWER_FRACTION = 0.2;
    public static final double NO_POWER_FRACTION = 0;


    public Duration duration = null;
    public DriveBase driveBase = null;

    private Odometry odometry = null;

    private FtcDashboard dashboard = null;
    private Telemetry dashboardTelemetry = null;

    private Intake intake = null;
    public Yeeters yeeter = null;
    public Feeders feeder = null;
    private Webcam webcam = null;
    private boolean useDash = false;
    private static final double kP = 100;
    private static final double kI = 10;
    private static double kF = 13;

    private void initHardware() {
        driveBase = new DriveBase(hardwareMap);
        yeeter = new Yeeters(hardwareMap);
        feeder = new Feeders(hardwareMap);
        odometry = new Odometry(hardwareMap);
        intake = new Intake(hardwareMap);
        webcam = new Webcam(hardwareMap, telemetry);
        if (useDash){
            dashboard = FtcDashboard.getInstance();
            dashboardTelemetry = dashboard.getTelemetry();
        }
        else{
            dashboardTelemetry = telemetry;
        }

        telemetry.addData("Status", "Initialized");
    }
    @Override
    public void runOpMode() throws InterruptedException {
        initHardware();
        waitForStart();

        telemetry.addData("Status", "Starting");

        // Warm up Yeeters
        feeder.backwards();
        yeeter.startYeeters(1200);
        intake.holdPosition();

        // Move forward a small amount
        driveBase.odoMoveLoop(0, -6.0, 0, dashboardTelemetry, odometry);
        intake.holdPosition();
        for(int i=0; i<10; i++){
            sleep(1000);
            webcam.loop(telemetry);
        }
        webcam.loop(telemetry);

        // Warm up Yeeters and wait
        //sleep(12000);

        // Shoot
        if (Math.abs(webcam.getTargetX())<3 && webcam.getTargetDistance()!=0) {
            feeder.forwards();
            sleep(3500);
            feeder.backwards();
        }

        // Move forward to parking
        driveBase.odoMoveLoop(42, -15, 0, dashboardTelemetry, odometry);
        intake.holdPosition();

        driveBase.stop();
    }
}