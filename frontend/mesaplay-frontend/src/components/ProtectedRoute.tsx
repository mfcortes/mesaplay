import { Navigate } from "react-router-dom";
import { getSession } from "../features/auth/session";

type Props = {
  children: JSX.Element;
};

export function ProtectedRoute({ children }: Props) {
  const session = getSession();
  if (!session?.sessionToken) {
    return <Navigate to="/login" replace />;
  }
  return children;
}
