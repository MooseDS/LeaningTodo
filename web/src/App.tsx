import { Helmet } from 'react-helmet-async';
import { Dashboard } from './pages/Dashboard';

function App() {
  return (
    <>
      <Helmet>
        <title>Minimal Todo</title>
      </Helmet>
      <Dashboard />
    </>
  );
}

export default App;


