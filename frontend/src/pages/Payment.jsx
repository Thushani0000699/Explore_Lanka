import { useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';

import { useData, ErrorBox, Loading } from '../components/UI';
import { api, errorMessage } from '../lib/api';
import { money } from '../lib/travel';

export default function Payment() {

    const { bookingId } = useParams();
    const navigate = useNavigate();

    // Get booking details
    const {
        data: booking,
        error: bookingError,
        loading
    } = useData(`/bookings/${bookingId}`);

    const [paymentMethod, setPaymentMethod] = useState('CARD');
    const [error, setError] = useState('');
    const [busy, setBusy] = useState(false);
    const [success, setSuccess] = useState(false);

    // Create payment
    async function pay(e) {

        e.preventDefault();

        setError('');
        setBusy(true);

        try {

            await api.post('/payments', {
                bookingId: Number(bookingId),
                amount: booking.totalPrice,
                paymentMethod: paymentMethod
            });

            setSuccess(true);

        } catch (e) {

            setError(errorMessage(e));

        } finally {

            setBusy(false);
        }
    }

    if (loading) {
        return <Loading />;
    }

    if (bookingError) {
        return <ErrorBox message={bookingError} />;
    }

    // Payment success message
    if (success) {
        return (
            <div className="panel form-stack">

                <p className="eyebrow">
                    PAYMENT SUCCESSFUL
                </p>

                <h1>Thank you!</h1>

                <p>
                    Your payment for booking #{bookingId}
                    {' '}was successfully recorded.
                </p>

                <button
                    className="btn"
                    onClick={() =>
                        navigate('/dashboard/bookings')
                    }
                >
                    Back to bookings
                </button>

            </div>
        );
    }

    return (
        <div>

            <p className="eyebrow">
                COMPLETE YOUR PAYMENT
            </p>

            <h1>Payment</h1>

            <div className="panel form-stack">

                <h3>
                    {booking.tourPackage.packageName}
                </h3>

                <p className="muted">
                    Booking #{booking.bookingId}
                </p>

                <p className="muted">
                    {booking.numberOfPeople}
                    {' '}
                    {booking.numberOfPeople === 1
                        ? 'traveler'
                        : 'travelers'}
                </p>

                <hr />

                <div className="summary-line">
                    <span>Total amount</span>

                    <strong>
                        {money(booking.totalPrice)}
                    </strong>
                </div>

                <ErrorBox message={error} />

                <form
                    className="form-stack"
                    onSubmit={pay}
                >

                    <label>
                        Payment method

                        <select
                            value={paymentMethod}
                            onChange={e =>
                                setPaymentMethod(e.target.value)
                            }
                        >
                            <option value="CARD">
                                Card
                            </option>

                            <option value="CASH">
                                Cash
                            </option>
                        </select>
                    </label>

                    <button
                        className="btn"
                        disabled={busy}
                    >
                        {busy
                            ? 'Processing...'
                            : `Pay ${money(booking.totalPrice)}`}
                    </button>

                </form>

            </div>

        </div>
    );
}