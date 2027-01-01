package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Petrichor.AsyncLocalizer;

public class Constants {

    public static MecanumConfig drivetrainConfig = new MecanumConfig(
            c -> {
                c.frontLeftName.set("FLMotor");
                c.backLeftName.set("BLMotor");
                c.frontRightName.set("FRMotor");
                c.backRightName.set("BRMotor");

                c.frontLeftDirection.set(DcMotorSimple.Direction.FORWARD);
                c.backLeftDirection.set(DcMotorSimple.Direction.FORWARD);
                c.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
                c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);

                c.manualBrakeMode.set(true);
                c.powerThreshold.set(0.02);
            }
    );

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("odo");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(96.00);
        c.yPodOffset.set(-89.00);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.MM);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.8088842345280475);
                Controller secondaryTranslationalForward = Controller.proportional(0.2988611108733001);
                Controller primaryTranslationalLateral = Controller.proportional(0.7045808485078483);
                Controller secondaryTranslationalLateral = Controller.proportional(0.2603237967766406);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.009574109850822743));
                c.brake.set(Controller.proportionalFeedforward(0.00813799337319933));

                c.headingFeedback.set(Controller.proportional(5.203310386632178));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.05224099687536662, -8.24673978959111E-4));

                c.linearBrakeCoefficients.set(Matrix.diag(0.13145535555295976, 0.22076933471551685));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0019263868520606499, -7.24978889868451E-4));

                c.maxAchievableForwardVelocity.set(95.47469829052832);
                c.maxAchievableStrafeVelocity.set(76.85173954730638);
                c.naturalForwardDeceleration.set(22.725628431197972);
                c.naturalStrafeDeceleration.set(65.49446022392802);
            }
    );


    public static Follower create(HardwareMap h) {
        return new Follower(
                new AsyncLocalizer(new PinpointLocalizer(h, localizerConfig)),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
}