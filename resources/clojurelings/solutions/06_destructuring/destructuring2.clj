(ns clojurelings.destructuring2
  (:require [clojure.test :refer [deftest is]]))

(defn describe-user [{:keys [name role] :or {role "user"}}]
  (str name " (" role ")"))

(defn tag-user [{:keys [name role] :or {role "user"} :as user}]
  (assoc user :described (str name " (" role ")")))

(deftest map-destructuring-test
  (is (= "Ada (admin)" (describe-user {:name "Ada" :role "admin"})))
  (is (= "Bob (user)" (describe-user {:name "Bob"})))
  (is (= {:name "Bob" :described "Bob (user)"}
         (tag-user {:name "Bob"}))))
