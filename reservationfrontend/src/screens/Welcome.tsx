import React, { useRef } from 'react';
import { gsap } from 'gsap';
import { useGSAP } from '@gsap/react';
import '../style/welcome.css';
import {useAuth} from "../App.tsx";

const CarRentalWelcome: React.FC = () => {
    const { user } = useAuth();
    const welcomeRef = useRef<HTMLDivElement>(null);
    const titleRef = useRef<HTMLHeadingElement>(null);
    const subtitleRef = useRef<HTMLParagraphElement>(null);
    const buttonRef = useRef<HTMLButtonElement>(null);
    const backgroundRef = useRef<HTMLDivElement>(null);
    const loginButtonRef = useRef<HTMLButtonElement | null>(null);

    useGSAP(() => {
        const tl = gsap.timeline();

        const elementsToAnimate = [
            loginButtonRef.current,
            titleRef.current,
            subtitleRef.current,
            buttonRef.current
        ].filter(Boolean);

        gsap.set(elementsToAnimate, {
            opacity: 0,
            y: 50
        });

        gsap.to(backgroundRef.current, {
            rotation: 360,
            duration: 60,
            repeat: -1,
            ease: "none"
        });

        if (loginButtonRef.current) {
            tl.to(loginButtonRef.current, {
                opacity: 1,
                y: 0,
                duration: 0.5,
                ease: "power1.inOut"
            });
        }

        tl.to(titleRef.current, {
            opacity: 1,
            y: 0,
            duration: 1,
            ease: "power3.out"
        })
            .to(subtitleRef.current, {
                opacity: 1,
                y: 0,
                duration: 0.8,
                ease: "power3.out"
            }, "-=0.8")
            .to(buttonRef.current, {
                opacity: 1,
                y: 0,
                duration: 0.1,
                ease: "power1.in"
            }, "-=0.7");

    }, []);

    const handleCatalogClick = () => {
        const tl = gsap.timeline();

        const elementsToExit = [
            titleRef.current,
            subtitleRef.current,
            buttonRef.current,
            loginButtonRef.current
        ].filter(Boolean);

        tl.to(elementsToExit, {
            opacity: 0,
            y: -30,
            duration: 0.3,
            stagger: 0.1,
            ease: "power2.in"
        })
            .call(() => {
                window.location.href = '/ui/vehicles';
            });
    };

    const handleLoginClick = () => {
        const tl = gsap.timeline();
        tl.to([titleRef.current, subtitleRef.current, buttonRef.current, loginButtonRef.current], {
            opacity: 0,
            y: -30,
            duration: 0.6,
            stagger: 0.1,
            ease: "power2.in"
        })
            .call(() => {
                window.location.href = 'http://localhost:8084/me';
            });
    };

    return (
        <div
            ref={welcomeRef}
            className="car-rental-welcome min-vh-100 d-flex align-items-center justify-content-center position-relative overflow-hidden"
        >
            {/* Login Button - Top Right */}
            {!user && <div className="position-absolute top-0 end-0 p-4">
                <button
                    style={{opacity: 0}}
                    ref={loginButtonRef}
                    onClick={handleLoginClick}
                    className="login-btn btn btn-outline-light px-4 py-2 mx-2 rounded-pill fw-medium"
                >
                    Login
                </button>
            </div>}

            {/* Animated Background Elements */}
            <div
                ref={backgroundRef}
                className="background-gradient position-absolute"
            />

            {/* Floating geometric shapes */}
            <div className="floating-shapes position-absolute w-100 h-100">
                <div className="shape shape-1 position-absolute rounded-circle" />
                <div className="shape shape-2 position-absolute rounded-circle" />
                <div className="shape shape-3 position-absolute" />
            </div>

            {/* Main Content */}
            <div className="container text-center">
                <div className="row justify-content-center">
                    <div className="col-lg-8 col-xl-6">
                        <h1
                            ref={titleRef}
                            className="car-rental-title display-2 fw-bold mb-4"
                        >
                            CarRental
                        </h1>

                        <p
                            ref={subtitleRef}
                            className="car-rental-subtitle lead mb-5"
                        >
                            Experience premium car rentals with unmatched convenience.
                            From luxury sedans to rugged SUVs, find your perfect ride today.
                        </p>

                        <button
                            style={{opacity: 0}}
                            ref={buttonRef}
                            onClick={handleCatalogClick}
                            className="car-rental-btn btn btn-lg px-5 py-3 border-0 rounded-pill fw-semibold text-white position-relative overflow-hidden"
                            onMouseEnter={(e) => {
                                e.currentTarget.style.boxShadow = '0 15px 40px rgba(59, 130, 246, 0.4)';
                            }}
                            onMouseLeave={(e) => {
                                e.currentTarget.style.boxShadow = '0 10px 30px rgba(59, 130, 246, 0.3)';
                            }}
                        >
              <span className="position-relative z-index-1">
                Browse Car Catalog
              </span>

                            {/* Button shine effect */}
                            <div className="btn-shine position-absolute top-0 start-0 w-100 h-100" />
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default CarRentalWelcome;